import { useEffect, useState } from "react";
import { api } from "../api";

const STATUS_LABEL = {
  ORDERED: "주문 접수",
  PREPARING: "준비 중",
  COMPLETED: "완료",
  CANCELED: "취소됨",
};

// 현재 상태 → 다음 상태와 버튼 문구 (COMPLETED, CANCELED는 키가 없어 버튼이 안 나온다)
const NEXT = {
  ORDERED: { status: "PREPARING", label: "준비 시작" },
  PREPARING: { status: "COMPLETED", label: "완료 처리" },
};

function StaffOrders({ me }) {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0);

  useEffect(() => {
    if (!me || me.role !== "STAFF") return;
    api.get("/staff/orders").then(setOrders).catch((err) => setError(err.message));
  }, [me, reload]);

  const handleChange = async (id, status) => {
    setError("");
    try {
      await api.put(`/staff/orders/${id}/status`, { status });
      setReload((n) => n + 1);
    } catch (err) {
      setError(err.message); // 상태 규칙 위반(409) 등 서버 메시지
    }
  };

  if (!me) return <div className="card"><p>로그인이 필요합니다.</p></div>;
  if (me.role !== "STAFF") return <div className="card"><p>직원만 접근할 수 있습니다.</p></div>;

  // 원본을 건드리지 않게 복사([...])한 뒤 최신 주문이 위로 오도록 정렬
  const sorted = [...orders].sort((a, b) => b.id - a.id);

  return (
    <div>
      <h2 className="title">전체 주문 (직원)</h2>
      {error && <p className="msg msg-error">{error}</p>}
      {sorted.length === 0 && <p className="muted">주문이 없습니다.</p>}

      {sorted.map((o) => (
        <div key={o.id} className="card order-card">
          <div className="order-head">
            <span className="order-no">주문 #{o.id}</span>
            <span className={`badge badge-${o.status}`}>{STATUS_LABEL[o.status] ?? o.status}</span>
            <span className="order-date">{new Date(o.createdAt).toLocaleString("ko-KR")}</span>
          </div>
          <ul className="order-items">
            {o.items.map((it, i) => (
              <li key={i}>{it.menuName} × {it.quantity}</li>
            ))}
          </ul>
          <div className="order-price">
            <b>결제 금액 {o.finalPrice.toLocaleString()}원</b>
            {/* 다음 단계가 있는 상태일 때만 버튼 표시 */}
            {NEXT[o.status] && (
              <button
                className="btn btn-primary btn-small"
                onClick={() => handleChange(o.id, NEXT[o.status].status)}
              >
                {NEXT[o.status].label}
              </button>
            )}
          </div>
        </div>
      ))}
    </div>
  );
}

export default StaffOrders;