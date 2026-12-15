import { StarIcon } from '../layout/Ornaments';

export const STEPS = ['Customer', 'Shipping', 'Payment', 'Review'] as const;

/** Progress drawn as stars on a line: done steps are gold stars, the current one is numbered. */
export default function CheckoutSteps({ current }: { current: number }) {
  return (
    <ol className="steps" aria-label="Checkout progress">
      {STEPS.map((label, index) => {
        const state = index < current ? 'done' : index === current ? 'current' : 'upcoming';
        return (
          <li key={label} className={state} aria-current={state === 'current' ? 'step' : undefined}>
            <span className="marker">{state === 'done' ? <StarIcon size={30} /> : index + 1}</span>
            {label}
            {state === 'done' && <span className="visually-hidden"> (completed)</span>}
          </li>
        );
      })}
    </ol>
  );
}
