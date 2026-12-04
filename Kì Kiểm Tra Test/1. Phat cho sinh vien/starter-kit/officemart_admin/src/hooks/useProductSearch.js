import { useEffect, useState } from 'react';
import api from '../api/axiosClient.js';

/** Tải sản phẩm theo bộ lọc; hủy request cũ để response chậm không ghi đè dữ liệu mới. */
export default function useProductSearch({ q = '', category = '', status = '', page = 1, limit = 10, reloadToken = 0 }) {
  const [data, setData] = useState([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const controller = new AbortController();
    let active = true;

    async function load() {
      setLoading(true);
      setError('');
      try {
        const response = await api.get('/products', {
          params: { q: q.trim(), category, status, page, limit },
          signal: controller.signal,
        });
        if (!active) return;
        setData(Array.isArray(response.data?.data) ? response.data.data : []);
        setTotal(Number(response.data?.total) || 0);
      } catch (err) {
        if (!active || err.code === 'ERR_CANCELED' || err.name === 'CanceledError') return;
        setError(err.response?.data?.message || 'Không thể tải danh sách sản phẩm. Vui lòng thử lại.');
        setData([]);
        setTotal(0);
      } finally {
        if (active) setLoading(false);
      }
    }

    load();
    return () => {
      active = false;
      controller.abort();
    };
  }, [q, category, status, page, limit, reloadToken]);

  return { data, total, loading, error };
}
