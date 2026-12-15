import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from './client';
import { placeOrder, toOrderResult, toRequestBody, type OrderInput } from './orders';

const ORDER: OrderInput = {
  customer: { name: ' Alex Kim ', email: 'alex@example.edu ' },
  items: [{ itemId: 'cl-001', quantity: 2 }],
  shipping: { recipientName: 'Alex', addressLine1: '1 College Rd', addressLine2: '  ', city: 'Columbus', state: 'oh', zip: '43210' },
  payment: { cardHolderName: 'Alex Kim', cardNumber: '4111 1111 1111 1111', expirationDate: '12/30', cvv: '123' },
};

afterEach(() => vi.unstubAllGlobals());

describe('toRequestBody', () => {
  it('sends card digits only, trims fields and sends a blank second line as null', () => {
    const body = toRequestBody(ORDER);
    expect(body.payment.cardNumber).toBe('4111111111111111');
    expect(body.customer).toEqual({ name: 'Alex Kim', email: 'alex@example.edu' });
    expect(body.shipping.addressLine2).toBeNull();
    expect(body.shipping.state).toBe('OH');
  });
});

describe('toOrderResult', () => {
  it('maps 400 field errors', () => {
    const result = toOrderResult(new ApiError(400, { error: 'VALIDATION_FAILED', message: 'Some fields are missing or invalid.', details: { 'shipping.zip': 'Bad ZIP' } }, ''));
    expect(result).toEqual({ kind: 'invalid', fieldErrors: { 'shipping.zip': 'Bad ZIP' }, message: 'Some fields are missing or invalid.' });
  });
  it('maps 409 shortages', () => {
    const result = toOrderResult(new ApiError(409, { error: 'INSUFFICIENT_STOCK', details: { shortages: [{ itemId: 'cl-002', requested: 2, available: 1 }, { bad: true }] } }, ''));
    expect(result).toEqual({ kind: 'insufficientStock', shortages: [{ itemId: 'cl-002', requested: 2, available: 1 }] });
  });
  it('maps a missing item, a network failure and a gateway error', () => {
    expect(toOrderResult(new ApiError(404, { error: 'ITEM_NOT_FOUND' }, '')).kind).toBe('itemNotFound');
    expect(toOrderResult(new ApiError(0, null, '')).kind).toBe('unavailable');
    expect(toOrderResult(new ApiError(502, '<html>Bad Gateway</html>', '')).kind).toBe('unavailable');
  });
});

describe('placeOrder', () => {
  it('posts JSON to /api/orders and returns the confirmation', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify({ confirmationNumber: 'CL-000001', total: 90, lines: [] }), { status: 201 }));
    vi.stubGlobal('fetch', fetchMock);
    const result = await placeOrder(ORDER);
    expect(result).toEqual({ kind: 'confirmed', confirmation: { confirmationNumber: 'CL-000001', total: 90, lines: [] } });
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe('/api/orders');
    expect(init.method).toBe('POST');
    expect(JSON.parse(init.body).payment.cardNumber).toBe('4111111111111111');
  });
  it('never throws for a network error', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
    expect((await placeOrder(ORDER)).kind).toBe('unavailable');
  });
});
