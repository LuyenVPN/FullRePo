import ProductTable from '../components/ProductTable.jsx';
import sampleProducts from '../data/sample.js';

export default function Home() {
  return (
    <>
      <header className="topbar">
        <div className="topbar__content">OfficeMart Admin</div>
      </header>
      <main className="page">
        <div className="page__heading">
          <h1>Sản phẩm</h1>
          <button className="button button--primary" type="button">
            Thêm sản phẩm
          </button>
        </div>
        <ProductTable products={sampleProducts} />
      </main>
    </>
  );
}