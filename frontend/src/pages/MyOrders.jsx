import { useEffect, useState } from "react";
import { api } from "../api";

const STATUS_LABEL = {
  ORDERED: "주문 접수",
  PREPARING: "준비 중",
  COMPLETED: "완료",
  CANCELED: "취소됨",
};

function MyOrders({ me }) {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0); // 값이 바뀌면 목록을 다시 불러오는 신호

  useEffect(() => {
    if (!me) return;
    api.get("/orders").then(setOrders).catch((err) => setError(err.message));
  }, [me, reload]);

  const handleCancel = async (id) => {
    setError("");
    try {
      await api.put(`/orders/${id}/cancel`); // 서버가 상태 변경과 재고 복구 처리
      setReload((n) => n + 1);               // 목록 다시 조회
    } catch (err) {
      setError(err.message);
    }
  };

  if (!me) return <div className="card"><p>로그인이 필요합니다.</p></div>;

  return (
    <div>
      <h2 className="title">내 주문</h2>
      {error && <p className="msg msg-error">{error}</p>}
      {orders.length === 0 && <p className="muted">주문 내역이 없습니다.</p>}

      {orders.map((o) => (
        <div key={o.id} className="card order-card">
          <div className="order-head">
            <span className="order-no">주문 #{o.id}</span>
            {/* 상태별 색상 배지: 클래스 이름에 상태 값을 붙인다 */}
            <span className={`badge badge-${o.status}`}>{STATUS_LABEL[o.status] ?? o.status}</span>
            <span className="order-date">{new Date(o.createdAt).toLocaleString("ko-KR")}</span>
          </div>
          <ul className="order-items">
            {o.items.map((it, i) => (
              <li key={i}>{it.menuName} × {it.quantity}</li>
            ))}
          </ul>
          <div className="order-price">
            <span>
              {o.discountAmount > 0 && (
                <span className="discount">할인 -{o.discountAmount.toLocaleString()}원</span>
              )}
              <b>결제 금액 {o.finalPrice.toLocaleString()}원</b>
            </span>
            {/* ORDERED 상태일 때만 취소 버튼 표시 */}
            {o.status === "ORDERED" && (
              <button className="btn btn-danger btn-small" onClick={() => handleCancel(o.id)}>
                주문 취소
              </button>
            )}
          </div>
        </div>
      ))}
    </div>
  );
}

export default MyOrders;