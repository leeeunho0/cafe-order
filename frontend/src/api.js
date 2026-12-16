// 서버 주소를 한 곳에 모아 두면 나중에 바꾸기 쉽다
const BASE_URL = "http://localhost:8080";

// 모든 API 호출이 지나가는 공통 함수
const request = async (method, url, body) => {
  const res = await fetch(BASE_URL + url, {
    method,
    credentials: "include", // 세션 쿠키 주고받기 (이게 없으면 로그인이 유지되지 않음)
    headers: { "Content-Type": "application/json" },
    body: body ? JSON.stringify(body) : undefined,
  });

  if (res.status === 204) return null; // 로그아웃은 본문이 없는 204

  const data = await res.json().catch(() => null);
  if (!res.ok) {
    // 서버의 ErrorResponse {status, message} 중 message를 그대로 화면에 보여 줌
    throw new Error(data ? data.message : "요청에 실패했습니다.");
  }
  return data;
};

export const api = {
  get: (url) => request("GET", url),
  post: (url, body) => request("POST", url, body),
  put: (url, body) => request("PUT", url, body),
};