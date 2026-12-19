import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { api } from "./api";
import "./App.css"; // 디자인: 스타일 파일 불러오기
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Menus from "./pages/Menus";
import MyOrders from "./pages/MyOrders";
import StaffOrders from "./pages/StaffOrders";

// 홈 화면: 로그인 여부에 따라 안내 문구와 버튼이 바뀐다
function Home({ me }) {
  return (
    <div className="card hero">
      <h1>☕ 카페 주문 시스템</h1>
      {me ? (
        <>
          <p className="muted">{me.name}님, 환영합니다!</p>
          <Link className="btn btn-primary" to="/menu">주문하러 가기</Link>
          <Link className="btn btn-outline" to="/orders">내 주문 보기</Link>
        </>
      ) : (
        <>
          <p className="muted">로그인하고 메뉴를 주문해 보세요.</p>
          <Link className="btn btn-primary" to="/login">로그인</Link>
          <Link className="btn btn-outline" to="/signup">회원가입</Link>
        </>
      )}
    </div>
  );
}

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

  if (loading) return <p className="container muted">로딩 중...</p>;

  return (
    <BrowserRouter>
      <header className="navbar">
        <nav className="navbar-inner">
          <Link className="brand" to="/">☕ 카페</Link>
          <Link to="/menu">메뉴·주문</Link>
          <Link to="/orders">내 주문</Link>
          {me?.role === "STAFF" && <Link to="/staff">직원 주문 관리</Link>}
          <span className="spacer" />
          {me ? (
            <>
              <span className="user-info">{me.name}님 ({me.role})</span>
              <button className="btn btn-outline btn-small" onClick={handleLogout}>로그아웃</button>
            </>
          ) : (
            <>
              <Link to="/login">로그인</Link>
              <Link to="/signup">회원가입</Link>
            </>
          )}
        </nav>
      </header>

      <main className="container">
        <Routes>
          <Route path="/" element={<Home me={me} />} />
          <Route path="/login" element={<Login setMe={setMe} />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="/menu" element={<Menus me={me} />} />
          <Route path="/orders" element={<MyOrders me={me} />} />
          <Route path="/staff" element={<StaffOrders me={me} />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App;