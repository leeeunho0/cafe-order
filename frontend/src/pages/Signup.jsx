import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api";

function Signup() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [name, setName] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.post("/members/signup", { username, password, name });
      alert("가입 완료! 로그인해 주세요.");
      navigate("/login");
    } catch (err) {
      setError(err.message); // 중복 아이디 등 서버 메시지 표시
    }
  };

  return (
    <form className="card auth-card" onSubmit={handleSubmit}>
      <h2 className="title">회원가입</h2>
      <div className="field">
        <label>아이디</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)} />
      </div>
      <div className="field">
        <label>비밀번호</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
      </div>
      <div className="field">
        <label>이름</label>
        <input value={name} onChange={(e) => setName(e.target.value)} />
      </div>
      {error && <p className="msg msg-error">{error}</p>}
      <button className="btn btn-primary" type="submit">가입하기</button>
      <p className="auth-link">이미 계정이 있나요? <Link to="/login">로그인</Link></p>
    </form>
  );
}

export default Signup;