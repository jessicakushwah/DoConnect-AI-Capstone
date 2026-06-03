export function getStoredUser() {
  return JSON.parse(localStorage.getItem("doconnectUser") || "null");
}

export function saveStoredUser(user) {
  localStorage.setItem("doconnectUser", JSON.stringify(user));
}

export function clearStoredUser() {
  localStorage.removeItem("doconnectUser");
}
