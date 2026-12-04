import { useEffect, useState } from 'react';

const EMPTY = { name: '', sku: '', category: 'keyboard', price: '', stock: '', status: 'active' };

export default function ProductFormModal({ open, product, categories, onClose, onSubmit, saving, formError }) {
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});

  useEffect(() => {
    if (!open) return;
    setForm(product ? {
      name: product.name ?? '', sku: product.sku ?? '', category: product.category ?? 'keyboard',
      price: String(product.price ?? ''), stock: String(product.stock ?? ''), status: product.status ?? 'active',
    } : EMPTY);
    setErrors({});
  }, [open, product]);

  if (!open) return null;

  function update(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
  }

  function submit(event) {
    event.preventDefault();
    const next = {};
    if (form.name.trim().length < 3 || form.name.trim().length > 100) next.name = 'Tên sản phẩm từ 3 đến 100 ký tự.';
    if (!/^[A-Z]{3}-\d{4}$/.test(form.sku)) next.sku = 'SKU phải có dạng ABC-1234.';
    if (!form.category) next.category = 'Vui lòng chọn danh mục.';
    if (form.price === '' || !Number.isFinite(Number(form.price)) || Number(form.price) <= 0) next.price = 'Giá phải lớn hơn 0.';
    if (form.stock === '' || !Number.isInteger(Number(form.stock)) || Number(form.stock) < 0) next.stock = 'Tồn kho phải là số nguyên không âm.';
    if (Object.keys(next).length) { setErrors(next); return; }
    onSubmit({ ...form, name: form.name.trim(), price: Number(form.price), stock: Number(form.stock) });
  }

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="product-form-title">
        <div className="modal-heading"><h2 id="product-form-title">{product ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm'}</h2><button className="icon-close" type="button" onClick={onClose} aria-label="Đóng">×</button></div>
        <form onSubmit={submit} noValidate>
          {formError && <div className="notice error" role="alert">{formError}</div>}
          <label>Tên sản phẩm<input name="name" value={form.name} onChange={update} maxLength={100} /></label>{errors.name && <small className="field-error">{errors.name}</small>}
          <label>SKU<input name="sku" value={form.sku} onChange={update} placeholder="VD: KEY-0009" /></label>{errors.sku && <small className="field-error">{errors.sku}</small>}
          <label>Danh mục<select name="category" value={form.category} onChange={update}>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select></label>{errors.category && <small className="field-error">{errors.category}</small>}
          <div className="form-grid">
            <div><label>Giá (₫)<input name="price" type="number" min="1" value={form.price} onChange={update} /></label>{errors.price && <small className="field-error">{errors.price}</small>}</div>
            <div><label>Tồn kho<input name="stock" type="number" min="0" step="1" value={form.stock} onChange={update} /></label>{errors.stock && <small className="field-error">{errors.stock}</small>}</div>
          </div>
          <label>Trạng thái<select name="status" value={form.status} onChange={update}><option value="active">Đang bán</option><option value="inactive">Ngừng bán</option></select></label>
          <div className="modal-actions"><button className="button button-secondary" type="button" onClick={onClose} disabled={saving}>Hủy</button><button className="button button-primary" type="submit" disabled={saving}>{saving ? 'Đang lưu…' : 'Lưu sản phẩm'}</button></div>
        </form>
      </section>
    </div>
  );
}
