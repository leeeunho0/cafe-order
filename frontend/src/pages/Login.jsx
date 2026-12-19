import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";

function Login({ setMe }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault(); // 폼 제출 시 페이지 새로고침 방지
    try {
      const me = await api.post("/members/login", { username, password });
      setMe(me);       // 로그인한 사람 정보를 App에 저장
      navigate("/");   // 성공하면 홈으로 이동
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <form className="card auth-card" onSubmit={handleSubmit}>
      <h2 className="title">로그인</h2>
      <div className="field">
        <label>아이디</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)} />
      </div>
      <div className="field">
        <label>비밀번호</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
      </div>
      {error && <p className="msg msg-error">{error}</p>}
      <button className="btn btn-primary" type="submit">로그인</button>
      <p className="auth-link">계정이 없나요? <Link to="/signup">회원가입</Link></p>
    </form>
  );
}

export default Login;