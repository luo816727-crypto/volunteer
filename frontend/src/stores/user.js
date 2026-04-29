import { defineStore } from "pinia";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: localStorage.getItem("volunteer-token") || "",
    userId: Number(localStorage.getItem("volunteer-user-id") || 0),
    username: localStorage.getItem("volunteer-username") || "",
    realName: localStorage.getItem("volunteer-real-name") || "",
    role: localStorage.getItem("volunteer-role") || "VOLUNTEER"
  }),
  actions: {
    setUser(payload) {
      this.token = payload.token;
      this.userId = payload.userId;
      this.username = payload.username;
      this.realName = payload.realName;
      this.role = payload.role;

      localStorage.setItem("volunteer-token", payload.token);
      localStorage.setItem("volunteer-user-id", String(payload.userId));
      localStorage.setItem("volunteer-username", payload.username);
      localStorage.setItem("volunteer-real-name", payload.realName);
      localStorage.setItem("volunteer-role", payload.role);
    },
    clearUser() {
      this.token = "";
      this.userId = 0;
      this.username = "";
      this.realName = "";
      this.role = "VOLUNTEER";

      localStorage.removeItem("volunteer-token");
      localStorage.removeItem("volunteer-user-id");
      localStorage.removeItem("volunteer-username");
      localStorage.removeItem("volunteer-real-name");
      localStorage.removeItem("volunteer-role");
    }
  }
});
