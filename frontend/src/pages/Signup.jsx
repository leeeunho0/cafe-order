import { useState } from "react";
import { useNavigate } from "react-router-dom";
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
      setError(err.message); // 400(빈 값), 409(중복 아이디) 메시지 표시
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <h2>회원가입</h2>
      <input placeholder="아이디" value={username} onChange={(e) => setUsername(e.target.value)} />
      <input type="password" placeholder="비밀번호" value={password} onChange={(e) => setPassword(e.target.value)} />
      <input placeholder="이름" value={name} onChange={(e) => setName(e.target.value)} />
      <button type="submit">가입하기</button>
      {error && <p style={{ color: "red" }}>{error}</p>}
    </form>
  );
}

export default Signup;