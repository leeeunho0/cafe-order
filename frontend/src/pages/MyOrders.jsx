import { useEffect, useState } from "react";
import { api } from "../api";

// 상태 코드 → 화면 표시 문구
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

  // reload가 바뀔 때마다 내 주문 목록 조회
  useEffect(() => {
    if (!me) return; // 로그인 안 했으면 조회하지 않음
    api.get("/orders").then(setOrders).catch((err) => setError(err.message));
  }, [me, reload]);

    const handleCancel = async (id) => {
    setError("");
    try {
      await api.put(`/orders/${id}/cancel`); // 서버가 상태 변경과 재고 복구를 처리
      setReload((n) => n + 1);               // reload 값을 바꿔 목록을 다시 조회
    } catch (err) {
      setError(err.message);                 // 이미 준비 중이면 서버가 거절한 메시지 표시
    }
  };

  if (!me) return <p>로그인이 필요합니다.</p>;

  return (
    <div>
      <h2>내 주문</h2>
      {error && <p style={{ color: "red" }}>{error}</p>}
      {orders.length === 0 && <p>주문 내역이 없습니다.</p>}

      {orders.map((o) => (
        <div key={o.id} style={{ border: "1px solid #ccc", padding: "8px", margin: "8px 0" }}>
          <b>주문 #{o.id}</b> · {STATUS_LABEL[o.status] ?? o.status}
          {/* 필드명이 다를 수 있어 후보를 ?? 로 이어서 읽는다 */}
          <ul>
            {(o.items ?? o.orderItems ?? []).map((it, i) => (
              <li key={i}>
                {it.menuName ?? it.name} × {it.quantity}
              </li>
            ))}
          </ul>
          <div>
            결제 금액:{" "}
            {(o.finalPrice ?? o.totalPrice ?? o.totalAmount ?? 0).toLocaleString()}원
          </div>
          {/* ORDERED 상태일 때만 취소 버튼 표시 */}
          {o.status === "ORDERED" && (
            <button onClick={() => handleCancel(o.id)}>주문 취소</button>
          )}
        </div>
      ))}

      {/* 임시 확인용: 서버 응답 원본. 화면이 맞게 나오면 이 줄은 삭제 */}
      <pre style={{ background: "#f4f4f4", fontSize: "12px" }}>
        {JSON.stringify(orders, null, 2)}
      </pre>
    </div>
  );
}

export default MyOrders;