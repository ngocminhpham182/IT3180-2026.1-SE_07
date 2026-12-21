import React from "react";
import { useAuth } from "../auth/AuthContext";
import { primaryRole } from "../components/navigation";
import ManagerDashboard from "./dashboards/ManagerDashboard";
import AccountantDashboard from "./dashboards/AccountantDashboard";
import AuthorityDashboard from "./dashboards/AuthorityDashboard";
import ResidentDashboard from "./dashboards/ResidentDashboard";
import "./Dashboard.css";

const DASHBOARDS = {
  BQT: ManagerDashboard,
  ACCOUNTANT: AccountantDashboard,
  AUTHORITY: AuthorityDashboard,
  RESIDENT: ResidentDashboard,
};

/** Trang chủ: mỗi vai trò một dashboard; tài khoản nhiều vai trò dùng vai trò chính. */
export default function HomePage() {
  const { user } = useAuth();
  const Dashboard = DASHBOARDS[primaryRole(user?.roles)];
  if (!Dashboard)
    return (
      <div className="dash-empty">
        Tài khoản chưa được phân quyền. Vui lòng liên hệ Ban quản trị.
      </div>
    );
  return <Dashboard />;
}
