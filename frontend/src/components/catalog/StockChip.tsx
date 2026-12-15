import { stockLabel, stockStatus } from '../../utils/stock';

export default function StockChip({ availableQuantity }: { availableQuantity: number }) {
  return <span className={`stock stock-${stockStatus(availableQuantity)}`}>{stockLabel(availableQuantity)}</span>;
}
