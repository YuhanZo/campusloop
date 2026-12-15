package com.campusloop.order;

import com.campusloop.order.inventory.InventoryClient;
import com.campusloop.order.inventory.InventoryItem;
import com.campusloop.order.inventory.ItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole order service (HTTP, validation, transaction, SQL) against MySQL 8.4 with the real schema and seed.
 * Only the inventory HTTP call is replaced: by default it reads the same database, so it reports true stock;
 * some tests make it report stale stock to reach the transaction's own stock check.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class OrderApiMySqlTest extends MySqlTestBase {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DataSource dataSource;

    @MockitoBean
    InventoryClient inventory;

    /** Fresh seed data before every test; inventory answers from the database. */
    @BeforeEach
    void setUp() {
        resetDatabase();
        doAnswer(call -> itemFromDatabase(call.getArgument(0))).when(inventory).getItem(anyString());
    }

    private void resetDatabase() {
        for (String table : List.of("SHIPPING_ADDRESS", "ORDER_LINE", "CUSTOMER_ORDER", "ITEM", "SELLER", "CATEGORY")) {
            jdbc.update("DELETE FROM " + table);
        }
        new ResourceDatabasePopulator(new FileSystemResource("../../db/seed.sql")).execute(dataSource);
    }

    private InventoryItem itemFromDatabase(String id) {
        List<InventoryItem> rows = jdbc.query("SELECT ID, NAME, PRICE, AVAILABLE_QUANTITY FROM ITEM WHERE ID = ?",
                (rs, n) -> new InventoryItem(rs.getString(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4)), id);
        if (rows.isEmpty()) {
            throw new ItemNotFoundException(id);
        }
        return rows.getFirst();
    }

    /** Inventory reports this stock regardless of the database, as if its answer were already out of date. */
    private void inventoryReportsStaleStock(String id, int stock) {
        InventoryItem real = itemFromDatabase(id);
        doReturn(new InventoryItem(real.id(), real.name(), real.price(), stock)).when(inventory).getItem(id);
    }

    private ResultActions postOrder(String itemsJson) throws Exception {
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(TestOrders.json(itemsJson)));
    }

    private int stock(String id) {
        return jdbc.queryForObject("SELECT AVAILABLE_QUANTITY FROM ITEM WHERE ID = ?", Integer.class, id);
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private void assertNoOrderRows() {
        assertThat(count("CUSTOMER_ORDER")).isZero();
        assertThat(count("ORDER_LINE")).isZero();
        assertThat(count("SHIPPING_ADDRESS")).isZero();
    }

    @Test
    void successfulOrderIsPersistedAndStockReduced() throws Exception { // AC-12, AC-18
        MvcResult result = postOrder("[{\"itemId\":\"cl-001\",\"quantity\":2}]")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(90.00))
                .andReturn();
        String confirmation = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.confirmationNumber");

        assertThat(stock("cl-001")).isEqualTo(1);
        Map<String, Object> order = jdbc.queryForMap("SELECT * FROM CUSTOMER_ORDER");
        assertThat(order.get("CONFIRMATION_NUMBER")).isNotNull().isEqualTo(confirmation);
        assertThat(confirmation).matches("CL-\\d{6}");
        assertThat(order.get("CUSTOMER_NAME")).isEqualTo("Alex Kim");
        assertThat(order.get("CUSTOMER_EMAIL")).isEqualTo("alex.kim@example.edu");
        assertThat((BigDecimal) order.get("TOTAL")).isEqualByComparingTo("90.00");
        assertThat((String) order.get("PAYMENT_REFERENCE")).startsWith("PAY-");
        assertThat(order.get("STATUS")).isEqualTo("Confirmed");

        Map<String, Object> line = jdbc.queryForMap("SELECT * FROM ORDER_LINE");
        assertThat(line.get("ORDER_ID")).isEqualTo(order.get("ID"));
        assertThat(line.get("ITEM_ID")).isEqualTo("cl-001");
        assertThat(line.get("ITEM_NAME")).isEqualTo("TI-84 Plus Graphing Calculator");
        assertThat((BigDecimal) line.get("UNIT_PRICE")).isEqualByComparingTo("45.00");
        assertThat(line.get("QUANTITY")).isEqualTo(2);
        assertThat((BigDecimal) line.get("LINE_TOTAL")).isEqualByComparingTo("90.00");

        Map<String, Object> address = jdbc.queryForMap("SELECT * FROM SHIPPING_ADDRESS");
        assertThat(address.get("ORDER_ID")).isEqualTo(order.get("ID"));
        assertThat(address).containsEntry("RECIPIENT_NAME", "Alex Kim").containsEntry("ADDRESS_LINE_1", "45 College Rd")
                .containsEntry("ADDRESS_LINE_2", "Apt 4").containsEntry("CITY", "Columbus")
                .containsEntry("STATE", "OH").containsEntry("ZIP", "43210");
    }

    @Test
    void insufficientStockRejectsTheWholeOrder() throws Exception { // AC-19
        postOrder("[{\"itemId\":\"cl-001\",\"quantity\":1},{\"itemId\":\"cl-002\",\"quantity\":2}]")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details.shortages.length()").value(1))
                .andExpect(jsonPath("$.details.shortages[0].itemId").value("cl-002"))
                .andExpect(jsonPath("$.details.shortages[0].requested").value(2))
                .andExpect(jsonPath("$.details.shortages[0].available").value(1));
        assertThat(stock("cl-001")).isEqualTo(3);
        assertThat(stock("cl-002")).isEqualTo(1);
        assertNoOrderRows();
    }

    @Test
    void failedDeductionRollsBackEarlierDeductions() throws Exception { // AC-19b
        // Both items pass the availability check, but cl-002 sold out since: cl-001 (first in ID order) is
        // deducted, then cl-002's conditional update fails inside the transaction.
        inventoryReportsStaleStock("cl-002", 1);
        jdbc.update("UPDATE ITEM SET AVAILABLE_QUANTITY = 0 WHERE ID = 'cl-002'");

        postOrder("[{\"itemId\":\"cl-002\",\"quantity\":1},{\"itemId\":\"cl-001\",\"quantity\":1}]")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details.shortages[0].itemId").value("cl-002"))
                .andExpect(jsonPath("$.details.shortages[0].available").value(0));
        assertThat(stock("cl-001")).isEqualTo(3); // the deduction was rolled back
        assertThat(stock("cl-002")).isZero();
        assertNoOrderRows();
    }

    @Test
    void invalidRequestsWriteNothing() throws Exception { // AC-13, AC-16b
        for (String items : List.of("[{\"itemId\":\"cl-001\",\"quantity\":1.9}]", "[{\"itemId\":\"cl-001\",\"quantity\":2.0}]",
                "[{\"itemId\":\"cl-001\",\"quantity\":\"2\"}]", "[{\"itemId\":\"cl-001\",\"quantity\":0}]",
                "[{\"itemId\":\"ćl-001\",\"quantity\":1}]", "[{\"itemId\":\"cl-020\",\"quantity\":60},{\"itemId\":\"cl-020\",\"quantity\":60}]")) {
            postOrder(items).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
        }
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(TestOrders.json("[{\"itemId\":\"cl-001\",\"quantity\":1}]").replace("Columbus", "C".repeat(65))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details['shipping.city']").value("City must be at most 64 characters."));
        assertThat(stock("cl-001")).isEqualTo(3);
        assertThat(stock("cl-020")).isEqualTo(4);
        assertNoOrderRows();
    }

    @Test
    void unknownItemWritesNothing() throws Exception { // AC-14
        postOrder("[{\"itemId\":\"cl-001\",\"quantity\":1},{\"itemId\":\"cl-999\",\"quantity\":1}]")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ITEM_NOT_FOUND"));
        assertThat(stock("cl-001")).isEqualTo(3);
        assertNoOrderRows();
    }

    @Test
    void noCardDataIsStoredOrLogged(CapturedOutput output) throws Exception { // AC-21
        // Only this request's output: MockMvc itself prints request bodies when another test's assertion fails.
        int start = output.getAll().length();
        postOrder("[{\"itemId\":\"cl-001\",\"quantity\":1}]").andExpect(status().isCreated());
        String logged = output.getAll().substring(start);

        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND (COLUMN_NAME LIKE '%CARD%' OR COLUMN_NAME LIKE '%CVV%')""",
                Integer.class)).isZero();
        List<String> textColumns = jdbc.queryForList("""
                SELECT CONCAT('`', TABLE_NAME, '`.`', COLUMN_NAME, '`') FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND DATA_TYPE IN ('char', 'varchar', 'text')""", String.class);
        for (String column : textColumns) {
            String table = column.substring(0, column.indexOf('.'));
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE " + column + " LIKE ? OR "
                    + column + " = ?", Integer.class, "%" + TestOrders.CARD_NUMBER + "%", TestOrders.CVV))
                    .as(column).isZero();
        }
        assertThat(logged).contains("Mock payment approved") // the order's log lines are in view
                .doesNotContain(TestOrders.CARD_NUMBER).doesNotContain("\"cvv\"")
                // cvv=987, cvv: 987, "cvv":"987", CVV 987 ...
                .doesNotContainPattern("(?i)cvv\\W{0,3}" + TestOrders.CVV);
    }

    @Test
    void lastUnitGoesToExactlyOneOfTwoConcurrentOrders() throws Exception { // AC-20
        inventoryReportsStaleStock("cl-002", 1); // both pass the availability check and race in the database
        List<Integer> statuses = new ArrayList<>();
        List<String> bodies = new ArrayList<>();
        for (MvcResult r : concurrently(
                () -> postOrder("[{\"itemId\":\"cl-002\",\"quantity\":1}]").andReturn(),
                () -> postOrder("[{\"itemId\":\"cl-002\",\"quantity\":1}]").andReturn())) {
            statuses.add(r.getResponse().getStatus());
            bodies.add(r.getResponse().getContentAsString());
        }
        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(bodies.get(statuses.indexOf(409))).contains("\"available\":0");
        assertThat(stock("cl-002")).isZero();
        assertThat(count("CUSTOMER_ORDER")).isEqualTo(1);
    }

    @Test
    void oppositeItemOrderNeverDeadlocks() throws Exception { // AC-20b
        for (int round = 0; round < 20; round++) {
            resetDatabase();
            List<MvcResult> results = concurrently(
                    () -> postOrder("[{\"itemId\":\"cl-001\",\"quantity\":1},{\"itemId\":\"cl-020\",\"quantity\":1}]").andReturn(),
                    () -> postOrder("[{\"itemId\":\"cl-020\",\"quantity\":1},{\"itemId\":\"cl-001\",\"quantity\":1}]").andReturn());
            // Stock covers both orders, so both must succeed: no deadlock error, no false rejection.
            for (MvcResult r : results) {
                assertThat(r.getResponse().getStatus()).as("round %d: %s", round, r.getResponse().getContentAsString())
                        .isEqualTo(201);
            }
            assertThat(stock("cl-001")).as("round %d", round).isEqualTo(1);
            assertThat(stock("cl-020")).as("round %d", round).isEqualTo(2);
            assertThat(count("CUSTOMER_ORDER")).as("round %d", round).isEqualTo(2);
        }
    }

    /** Runs both calls at the same moment and returns their results. */
    @SafeVarargs
    private static List<MvcResult> concurrently(Callable<MvcResult>... calls) throws Exception {
        CyclicBarrier start = new CyclicBarrier(calls.length);
        ExecutorService pool = Executors.newFixedThreadPool(calls.length);
        try {
            List<Future<MvcResult>> futures = new ArrayList<>();
            for (Callable<MvcResult> call : calls) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return call.call();
                }));
            }
            List<MvcResult> results = new ArrayList<>();
            for (Future<MvcResult> f : futures) {
                results.add(f.get(30, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }
}
