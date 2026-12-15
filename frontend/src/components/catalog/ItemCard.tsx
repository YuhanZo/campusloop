import { Link } from 'react-router-dom';
import type { Item } from '../../models/types';
import { itemPath } from '../../routes';
import { formatMoney } from '../../utils/money';
import ConditionBadge from './ConditionBadge';
import StockChip from './StockChip';

export default function ItemCard({ item }: { item: Item }) {
  const soldOut = item.availableQuantity <= 0;
  return (
    <article className={`item-card${soldOut ? ' sold-out' : ''}`}>
      <div className="photo">
        <ConditionBadge condition={item.condition} />
        {item.imageUrl && <img src={item.imageUrl} alt="" loading="lazy" width={400} height={400} />}
      </div>
      <div className="body">
        <h3>
          <Link to={itemPath(item.id)}>{item.name}</Link>
        </h3>
        <p className="seller-line">
          {item.seller.displayName} · {item.seller.major}
        </p>
        <StockChip availableQuantity={item.availableQuantity} />
        <p className="price">{formatMoney(item.price)}</p>
      </div>
    </article>
  );
}
