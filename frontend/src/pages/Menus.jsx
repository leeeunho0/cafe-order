import { useEffect, useState } from "react";
import { api } from "../api";

function Menus({ me }) {
  const [menus, setMenus] = useState([]);   // 서버에서 받은 메뉴 목록
  const [cart, setCart] = useState([]);     // 장바구니: [{ menuId, name, price, quantity }]
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // 화면이 처음 열릴 때 메뉴 목록 조회
  useEffect(() => {
    api.get("/menus").then(setMenus).catch((err) => setError(err.message));
  }, []);

  // 담기: 이미 있으면 수량 +1, 없으면 새로 추가
  const addToCart = (menu) => {
    setMessage("");
    setError("");
    setCart((prev) => {
      const found = prev.find((c) => c.menuId === menu.id);
      if (found) {
        return prev.map((c) =>
          c.menuId === menu.id ? { ...c, quantity: c.quantity + 1 } : c
        );
      }
      return [...prev, { menuId: menu.id, name: menu.name, price: menu.price, quantity: 1 }];
    });
  };

  // 수량 변경: 0 이하가 되면 장바구니에서 제거
  const changeQuantity = (menuId, diff) => {
    setCart((prev) =>
      prev
        .map((c) => (c.menuId === menuId ? { ...c, quantity: c.quantity + diff } : c))
        .filter((c) => c.quantity > 0)
    );
  };

  // reduce: 배열을 하나의 값(합계)으로 만든다
  const total = cart.reduce((sum, c) => sum + c.price * c.quantity, 0);

  const handleOrder = async () => {
    setError("");
    setMessage("");
    try {
      // 서버 요청 형태에 맞게 menuId, quantity만 보낸다 (가격은 서버가 DB에서 계산)
      await api.post("/orders", {
        items: cart.map((c) => ({ menuId: c.menuId, quantity: c.quantity })),
      });
      setCart([]);
      setMessage("주문이 완료되었습니다!");
      // 재고가 줄었으므로 메뉴 목록을 다시 불러온다
      api.get("/menus").then(setMenus);
    } catch (err) {
      setError(err.message); // 재고 부족(409) 등 서버 메시지를 그대로 표시
    }
  };

  if (!me) return <p>로그인이 필요합니다.</p>;

  return (
    <div>
      <h2>메뉴</h2>
      <ul>
        {menus.map((m) => (
          <li key={m.id}>
            {m.name} - {m.price.toLocaleString()}원 (재고 {m.stock})
            <button onClick={() => addToCart(m)} disabled={m.stock <= 0}>
              {m.stock <= 0 ? "품절" : "담기"}
            </button>
          </li>
        ))}
      </ul>

      <h2>장바구니</h2>
      {cart.length === 0 ? (
        <p>비어 있습니다.</p>
      ) : (
        <ul>
          {cart.map((c) => (
            <li key={c.menuId}>
              {c.name} × {c.quantity} = {(c.price * c.quantity).toLocaleString()}원
              <button onClick={() => changeQuantity(c.menuId, -1)}>-</button>
              <button onClick={() => changeQuantity(c.menuId, 1)}>+</button>
            </li>
          ))}
        </ul>
      )}
      <p>합계: {total.toLocaleString()}원 (할인은 주문 시 서버가 계산합니다)</p>
      <button onClick={handleOrder} disabled={cart.length === 0}>주문하기</button>

      {message && <p style={{ color: "green" }}>{message}</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
}

export default Menus;