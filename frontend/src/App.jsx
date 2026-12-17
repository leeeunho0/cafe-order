import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { api } from "./api";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Menus from "./pages/Menus"; // 10일차: 메뉴/장바구니 화면

function App() {
  const [me, setMe] = useState(null);
  const [loading, setLoading] = useState(true);

  // 새로고침해도 서버 세션에 로그인 정보가 있으면 복구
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
        <Link to="/menu">메뉴·주문</Link> {/* 10일차: 메뉴 링크 추가 */}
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
        {/* 10일차: me를 넘겨서 로그인 여부를 화면에서 확인 */}
        <Route path="/menu" element={<Menus me={me} />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;