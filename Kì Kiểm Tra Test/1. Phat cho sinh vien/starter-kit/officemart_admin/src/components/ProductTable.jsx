import { categoryNames } from '../data/sample.js';

function formatPrice(price) {
  return `${new Intl.NumberFormat('vi-VN').format(price)} đ`;
}

function ProductStatus({ status }) {
  const isActive = status === 'active';

  return (
    <span
      className={`status ${isActive ? 'status--active' : 'status--inactive'}`}
      data-testid="product-status"
    >
      {isActive ? 'Đang bán' : 'Ngừng bán'}
    </span>
  );
}

function ProductActions() {
  return (
    <div className="product-actions">
      <button className="button button--outline" type="button">Sửa</button>
      <button className="button button--delete" type="button">Xoá</button>
    </div>
  );
}

export default function ProductTable({ products = [] }) {
  const newestFirst = [...products].sort((a, b) => (
    b.createdAt.localeCompare(a.createdAt) || b.id - a.id
  ));

  return (
    <>
      <div className="table-wrapper">
        <table className="product-table">
          <thead>
            <tr>
              <th scope="col">Tên</th>
              <th scope="col">SKU</th>
              <th scope="col">Danh mục</th>
              <th scope="col">Giá</th>
              <th scope="col">Tồn kho</th>
              <th scope="col">Trạng thái</th>
              <th scope="col">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {newestFirst.map((product) => (
              <tr data-testid="product-row" key={product.id}>
                <td>{product.name}</td>
                <td>{product.sku}</td>
                <td>{categoryNames[product.category] ?? product.category}</td>
                <td>{formatPrice(product.price)}</td>
                <td className={product.stock === 0 ? 'stock stock--empty' : 'stock'}>
                  {product.stock === 0 ? 'Hết hàng' : product.stock}
                </td>
                <td><ProductStatus status={product.status} /></td>
                <td><ProductActions /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="product-cards">
        {newestFirst.map((product) => (
          <article className="product-card" key={product.id}>
            <div className="product-card__row">
              <span className="product-card__label">Tên</span>
              <strong>{product.name}</strong>
            </div>
            <div className="product-card__row">
              <span className="product-card__label">SKU</span>
              <span>{product.sku}</span>
            </div>
            <div className="product-card__row">
              <span className="product-card__label">Danh mục</span>
              <span>{categoryNames[product.category] ?? product.category}</span>
            </div>
            <div className="product-card__row">
              <span className="product-card__label">Giá</span>
              <span>{formatPrice(product.price)}</span>
            </div>
            <div className="product-card__row">
              <span className="product-card__label">Tồn kho</span>
              <span className={product.stock === 0 ? 'stock stock--empty' : 'stock'}>
                {product.stock === 0 ? 'Hết hàng' : product.stock}
              </span>
            </div>
            <div className="product-card__row">
              <span className="product-card__label">Trạng thái</span>
              <ProductStatus status={product.status} />
            </div>
            <div className="product-card__row">
              <span className="product-card__label">Thao tác</span>
              <ProductActions />
            </div>
          </article>
        ))}
      </div>
    </>
  );
}
