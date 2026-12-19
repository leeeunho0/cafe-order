import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { api } from "./api";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Menus from "./pages/Menus";
import MyOrders from "./pages/MyOrders";
import StaffOrders from "./pages/StaffOrders"; // 12일차: 직원 화면

function App() {
  const [me, setMe] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get("/members/me")
      .then(setMe)
      .catch(() => setMe(null))
      .finally(() => setLoading(false));
  }, []);

  const handleLogout = async () => {
    await api.post("/members/logout");
    setMe(null);
  };

  if (loading) return <p>로딩 중...</p>;

  return (
    <BrowserRouter>
      <nav style={{ display: "flex", gap: "12px", alignItems: "center" }}>
        <Link to="/">☕ 카페</Link>
        <Link to="/menu">메뉴·주문</Link>
        <Link to="/orders">내 주문</Link>
        {/* 12일차: 직원 계정일 때만 링크 표시 (?. 는 me가 null이어도 에러 없이 넘어감) */}
        {me?.role === "STAFF" && <Link to="/staff">직원 주문 관리</Link>}
        {me ? (
          <>
            <span>{me.name}님 ({me.role})</span>
            <button onClick={handleLogout}>로그아웃</button>
          </>
        ) : (
          <>
            <Link to="/login">로그인</Link>
            <Link to="/signup">회원가입</Link>
          </>
        )}
      </nav>

      <Routes>
        <Route path="/" element={me ? <p>환영합니다!</p> : <p>로그인이 필요합니다.</p>} />
        <Route path="/login" element={<Login setMe={setMe} />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/menu" element={<Menus me={me} />} />
        <Route path="/orders" element={<MyOrders me={me} />} />
        <Route path="/staff" element={<StaffOrders me={me} />} /> {/* 12일차 */}
      </Routes>
    </BrowserRouter>
  );
}

export default App;