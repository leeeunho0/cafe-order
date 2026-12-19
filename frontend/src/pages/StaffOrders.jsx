import { useEffect, useState } from "react";
import { api } from "../api";

const STATUS_LABEL = {
  ORDERED: "주문 접수",
  PREPARING: "준비 중",
  COMPLETED: "완료",
  CANCELED: "취소됨",
};

// 현재 상태 → 다음 상태와 버튼 문구 (ORDERED → PREPARING → COMPLETED)
// COMPLETED, CANCELED는 키가 없으므로 버튼이 나오지 않는다
const NEXT = {
  ORDERED: { status: "PREPARING", label: "준비 시작" },
  PREPARING: { status: "COMPLETED", label: "완료 처리" },
};

function StaffOrders({ me }) {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0); // 값이 바뀌면 목록 재조회

  // 직원일 때만 전체 주문 조회 (서버도 직원이 아니면 403으로 막는다)
  useEffect(() => {
    if (!me || me.role !== "STAFF") return;
    api.get("/staff/orders").then(setOrders).catch((err) => setError(err.message));
  }, [me, reload]);

  const handleChange = async (id, status) => {
    setError("");
    try {
      await api.put(`/staff/orders/${id}/status`, { status }); // 본문: {"status":"PREPARING"}
      setReload((n) => n + 1);                                 // 목록 다시 조회
    } catch (err) {
      setError(err.message); // 상태 규칙 위반(409) 등 서버 메시지 표시
    }
  };

  if (!me) return <p>로그인이 필요합니다.</p>;
  if (me.role !== "STAFF") return <p>직원만 접근할 수 있습니다.</p>;

  // 원본 배열을 건드리지 않고 복사([...])한 뒤 최신 주문이 위로 오게 정렬
  const sorted = [...orders].sort((a, b) => b.id - a.id);

  return (
    <div>
      <h2>전체 주문 (직원)</h2>
      {error && <p style={{ color: "red" }}>{error}</p>}
      {sorted.length === 0 && <p>주문이 없습니다.</p>}

      {sorted.map((o) => (
        <div key={o.id} style={{ border: "1px solid #ccc", padding: "8px", margin: "8px 0" }}>
          <b>주문 #{o.id}</b> · {STATUS_LABEL[o.status] ?? o.status} ·{" "}
          {new Date(o.createdAt).toLocaleString("ko-KR")}
          <ul>
            {o.items.map((it, i) => (
              <li key={i}>{it.menuName} × {it.quantity}</li>
            ))}
          </ul>
          <div>결제 금액: {o.finalPrice.toLocaleString()}원</div>
          {/* 다음 단계가 있는 상태일 때만 버튼 표시 */}
          {NEXT[o.status] && (
            <button onClick={() => handleChange(o.id, NEXT[o.status].status)}>
              {NEXT[o.status].label}
            </button>
          )}
        </div>
      ))}
    </div>
  );
}

export default StaffOrders;