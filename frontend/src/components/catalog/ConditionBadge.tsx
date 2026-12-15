import type { Condition } from '../../models/types';
import { StarIcon } from '../layout/Ornaments';

const CLASS: Record<Condition, string> = {
  New: 'badge-new',
  'Like New': 'badge-like-new',
  Good: 'badge-good',
  Fair: 'badge-fair',
};

/** The label always carries the meaning; colour and shape only reinforce it. */
export default function ConditionBadge({ condition }: { condition: Condition }) {
  return (
    <span className={`badge ${CLASS[condition] ?? 'badge-good'}`}>
      {condition === 'New' && <StarIcon size={11} />}
      {condition}
    </span>
  );
}
