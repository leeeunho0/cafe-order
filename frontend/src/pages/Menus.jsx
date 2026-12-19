import { useEffect, useState } from "react";
import { api } from "../api";

function Menus({ me }) {
  const [menus, setMenus] = useState([]);
  const [cart, setCart] = useState([]); // [{ menuId, name, price, quantity }]
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    api.get("/menus").then(setMenus).catch((err) => setError(err.message));
  }, []);

  // 담기: 이미 있으면 수량 +1, 없으면 새로 추가 (새 배열을 만들어 상태 변경)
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
      // 가격은 보내지 않고 menuId, quantity만 보낸다 (가격·할인은 서버가 계산)
      await api.post("/orders", {
        items: cart.map((c) => ({ menuId: c.menuId, quantity: c.quantity })),
      });
      setCart([]);
      setMessage("주문이 완료되었습니다!");
      api.get("/menus").then(setMenus); // 줄어든 재고 반영
    } catch (err) {
      setError(err.message); // 재고 부족(409) 등 서버 메시지를 그대로 표시
    }
  };

  if (!me) return <div className="card"><p>로그인이 필요합니다.</p></div>;

  return (
    <div className="layout">
      <section>
        <h2 className="title">메뉴</h2>
        <div className="menu-grid">
          {menus.map((m) => (
            <div key={m.id} className="menu-card">
              <div className="menu-name">{m.name}</div>
              <div className="menu-price">{m.price.toLocaleString()}원</div>
              <div className="menu-stock">재고 {m.stock}</div>
              <button
                className="btn btn-primary"
                onClick={() => addToCart(m)}
                disabled={m.stock <= 0}
              >
                {m.stock <= 0 ? "품절" : "담기"}
              </button>
            </div>
          ))}
        </div>
      </section>

      <aside className="card cart">
        <h2 className="title">장바구니</h2>
        {cart.length === 0 ? (
          <p className="muted">비어 있습니다.</p>
        ) : (
          <ul className="cart-list">
            {cart.map((c) => (
              <li key={c.menuId}>
                <div>
                  <b>{c.name}</b>
                  <div className="muted small">{(c.price * c.quantity).toLocaleString()}원</div>
                </div>
                <div className="qty">
                  <button className="btn-qty" onClick={() => changeQuantity(c.menuId, -1)}>-</button>
                  <span>{c.quantity}</span>
                  <button className="btn-qty" onClick={() => changeQuantity(c.menuId, 1)}>+</button>
                </div>
              </li>
            ))}
          </ul>
        )}
        <div className="total"><span>합계</span><b>{total.toLocaleString()}원</b></div>
        <p className="muted small">할인은 주문 시 서버가 계산합니다.</p>
        <button className="btn btn-primary" onClick={handleOrder} disabled={cart.length === 0}>
          주문하기
        </button>
        {message && <p className="msg msg-ok">{message}</p>}
        {error && <p className="msg msg-error">{error}</p>}
      </aside>
    </div>
  );
}

export default Menus;