import { useState, useEffect } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { api } from "./api";
import Login from "./pages/Login";
import Signup from "./pages/Signup";

function App() {
  const [me, setMe] = useState(null);         // 로그인한 사람 (없으면 null)
  const [loading, setLoading] = useState(true);

  // 처음 열 때(새로고침 포함) 서버 세션에 로그인 정보가 있는지 확인
  useEffect(() => {
    api.get("/members/me")
      .then(setMe)
      .catch(() => setMe(null)) // 로그인 안 한 상태면 401 → null
      .finally(() => setLoading(false));
  }, []);

  const handleLogout = async () => {
    await api.post("/members/logout");
    setMe(null);
  };

  if (loading) return <p>불러오는 중...</p>;

  return (
    <BrowserRouter>
      <nav style={{ display: "flex", gap: 12 }}>
        <Link to="/">☕ 카페</Link>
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
        <Route path="/" element={<h2>{me ? "환영합니다!" : "로그인이 필요합니다."}</h2>} />
        <Route path="/login" element={<Login setMe={setMe} />} />
        <Route path="/signup" element={<Signup />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;