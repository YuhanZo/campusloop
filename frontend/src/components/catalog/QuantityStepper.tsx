interface Props {
  value: number;
  min?: number;
  max: number;
  label: string;
  onChange: (value: number) => void;
  disabled?: boolean;
}

/** Plus and minus buttons with 44px targets; the value cannot leave [min, max]. */
export default function QuantityStepper({ value, min = 1, max, label, onChange, disabled }: Props) {
  return (
    <div className="stepper" role="group" aria-label={label}>
      <button type="button" onClick={() => onChange(value - 1)} disabled={disabled || value <= min} aria-label="Decrease quantity">
        −
      </button>
      <output aria-live="polite">{value}</output>
      <button type="button" onClick={() => onChange(value + 1)} disabled={disabled || value >= max} aria-label="Increase quantity">
        +
      </button>
    </div>
  );
}
