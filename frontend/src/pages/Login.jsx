import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { api } from "../api";

function Login({ setMe }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate(); // 코드 안에서 페이지 이동

  const handleSubmit = async (e) => {
    e.preventDefault(); // 폼 제출 시 페이지 새로고침 방지
    try {
      const me = await api.post("/members/login", { username, password });
      setMe(me);        // 로그인한 사람 정보를 App에 저장
      navigate("/");    // 로그인 성공 → 홈으로
    } catch (err) {
      setError(err.message); // 401 등의 서버 메시지 표시
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <h2>로그인</h2>
      <input placeholder="아이디" value={username} onChange={(e) => setUsername(e.target.value)} />
      <input type="password" placeholder="비밀번호" value={password} onChange={(e) => setPassword(e.target.value)} />
      <button type="submit">로그인</button>
      {error && <p style={{ color: "red" }}>{error}</p>}
      <p>계정이 없나요? <Link to="/signup">회원가입</Link></p>
    </form>
  );
}

export default Login;