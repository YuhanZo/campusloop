/** Digits only, at most 19 (the longest card numbers). From the Lab 6 frontend. */
export function cardNumberDigits(value: string): string {
  return value.replace(/\D/g, '').slice(0, 19);
}

/** Groups of four for display while typing: "4111 1111 1111 1111". */
export function formatCardNumber(value: string): string {
  return cardNumberDigits(value).replace(/(\d{4})(?=\d)/g, '$1 ');
}
