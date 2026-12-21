import React from "react";
import { Link, Navigate, Route, Routes, useLocation } from "react-router-dom";
import { useAuth, homeForRoles } from "./auth/AuthContext";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import HomePage from "./pages/HomePage";
import ApartmentsPage from "./pages/ApartmentsPage";
import HouseholdsPage from "./pages/HouseholdsPage";
import HouseholdDetailPage from "./pages/HouseholdDetailPage";
import ResidentsPage from "./pages/ResidentsPage";
import ResidentDetailPage from "./pages/ResidentDetailPage";
import UsersPage from "./pages/UsersPage";
import ProfilePage from "./pages/ProfilePage";
import SearchPage from "./pages/SearchPage";
import FeesPage from "./pages/FeesPage";
import PeriodsPage from "./pages/PeriodsPage";
import PeriodDetailPage from "./pages/PeriodDetailPage";
import MyHouseholdPage from "./pages/MyHouseholdPage";
import ResidentRequestsPage from "./pages/ResidentRequestsPage";
import ResidentRequestDetailPage from "./pages/ResidentRequestDetailPage";
import AuthorityLookupPage from "./pages/AuthorityLookupPage";
import AuthorityHouseholdPage from "./pages/AuthorityHouseholdPage";
import AuthorityResidentPage from "./pages/AuthorityResidentPage";
import CashPaymentPage from "./pages/CashPaymentPage";
import ReceiptsPage from "./pages/ReceiptsPage";
import ReceiptDetailPage from "./pages/ReceiptDetailPage";
import DebtTrackingPage from "./pages/DebtTrackingPage";
import MyFinancePage from "./pages/MyFinancePage";
import DonationCampaignsPage from "./pages/DonationCampaignsPage";
import DonationCampaignDetailPage from "./pages/DonationCampaignDetailPage";
import MyNotificationsPage from "./pages/MyNotificationsPage";
import PaymentInfoPage from "./pages/PaymentInfoPage";
import NotificationsPage from "./pages/NotificationsPage";
import NotificationBatchDetailPage from "./pages/NotificationBatchDetailPage";
import BankConfigPage from "./pages/BankConfigPage";
import UtilityChargesPage from "./pages/UtilityChargesPage";
import FeedbackPage from "./pages/FeedbackPage";
import FeedbackDetailPage from "./pages/FeedbackDetailPage";
import RepairRequestsPage from "./pages/RepairRequestsPage";
import RepairRequestDetailPage from "./pages/RepairRequestDetailPage";
import VehiclesPage from "./pages/VehiclesPage";
import FeeDashboardPage from "./pages/FeeDashboardPage";
import FeeReportPage from "./pages/FeeReportPage";
import DonationStatisticsPage from "./pages/DonationStatisticsPage";
import ResidenceReportPage from "./pages/ResidenceReportPage";
function Protected({ roles, children }) {
  const { token, user, loading } = useAuth();
  const location = useLocation();
  if (!token)
    return <Navigate to="/dang-nhap" state={{ from: location }} replace />;
  if (loading || !user)
    return <div className="boot-loading">Đang xác thực phiên đăng nhập...</div>;
  // Tài khoản mới tạo hoặc vừa được đặt lại mật khẩu phải đổi mật khẩu trước khi dùng chức năng khác.
  if (user.mustChangePassword && location.pathname !== "/ho-so")
    return <Navigate to="/ho-so" replace />;
  if (roles && !roles.some((r) => user.roles?.includes(r)))
    return (
      <div className="forbidden">
        <h1>Không có quyền truy cập</h1>
        <p>Tài khoản của bạn không có quyền sử dụng chức năng này.</p>
        <Link to="/">Quay về trang chủ</Link>
      </div>
    );
  return children;
}
export default function App() {
  const { token, user } = useAuth();
  return (
    <Routes>
      <Route
        path="/dang-nhap"
        element={
          token && user ? (
            <Navigate replace to={homeForRoles(user.roles)} />
          ) : (
            <LoginPage />
          )
        }
      />
      <Route
        element={
          <Protected>
            <Layout />
          </Protected>
        }
      >
        <Route index element={<HomePage />} />
        <Route path="ho-so" element={<ProfilePage />} />
        <Route
          path="ho-cua-toi"
          element={
            <Protected roles={["RESIDENT"]}>
              <MyHouseholdPage />
            </Protected>
          }
        />
        <Route
          path="de-nghi"
          element={
            <Protected roles={["RESIDENT"]}>
              <ResidentRequestsPage key="mine" />
            </Protected>
          }
        />
        <Route
          path="de-nghi/:id"
          element={
            <Protected roles={["RESIDENT"]}>
              <ResidentRequestDetailPage key="mine-detail" />
            </Protected>
          }
        />
        <Route
          path="duyet-de-nghi"
          element={
            <Protected roles={["BQT"]}>
              <ResidentRequestsPage key="management" management />
            </Protected>
          }
        />
        <Route
          path="duyet-de-nghi/:id"
          element={
            <Protected roles={["BQT"]}>
              <ResidentRequestDetailPage key="management-detail" management />
            </Protected>
          }
        />
        <Route
          path="tim-kiem"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <SearchPage />
            </Protected>
          }
        />
        <Route
          path="khoan-thu"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <FeesPage />
            </Protected>
          }
        />
        <Route
          path="ky-thu"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <PeriodsPage />
            </Protected>
          }
        />
        <Route
          path="ky-thu/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <PeriodDetailPage />
            </Protected>
          }
        />
        <Route
          path="can-ho"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <ApartmentsPage />
            </Protected>
          }
        />
        <Route
          path="ho-gia-dinh"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <HouseholdsPage />
            </Protected>
          }
        />
        <Route
          path="ho-gia-dinh/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <HouseholdDetailPage />
            </Protected>
          }
        />
        <Route
          path="nhan-khau"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <ResidentsPage />
            </Protected>
          }
        />
        <Route
          path="nhan-khau/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <ResidentDetailPage />
            </Protected>
          }
        />
        <Route
          path="tai-khoan"
          element={
            <Protected roles={["BQT"]}>
              <UsersPage />
            </Protected>
          }
        />
        {/* Sprint 2: US-07, US-15, US-16, US-17, US-18 */}
        <Route
          path="cong-no-cua-toi"
          element={
            <Protected roles={["RESIDENT"]}>
              <MyFinancePage />
            </Protected>
          }
        />
        <Route
          path="tra-cuu-cu-tru"
          element={
            <Protected roles={["AUTHORITY"]}>
              <AuthorityLookupPage />
            </Protected>
          }
        />
        <Route
          path="tra-cuu-cu-tru/ho/:id"
          element={
            <Protected roles={["AUTHORITY"]}>
              <AuthorityHouseholdPage />
            </Protected>
          }
        />
        <Route
          path="tra-cuu-cu-tru/nhan-khau/:id"
          element={
            <Protected roles={["AUTHORITY"]}>
              <AuthorityResidentPage />
            </Protected>
          }
        />
        <Route
          path="thu-tien"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <CashPaymentPage />
            </Protected>
          }
        />
        <Route
          path="phieu-thu"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <ReceiptsPage />
            </Protected>
          }
        />
        <Route
          path="phieu-thu/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <ReceiptDetailPage />
            </Protected>
          }
        />
        <Route
          path="cong-no"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <DebtTrackingPage />
            </Protected>
          }
        />
        <Route
          path="van-dong"
          element={
            <Protected roles={["BQT", "ACCOUNTANT", "RESIDENT"]}>
              <DonationCampaignsPage />
            </Protected>
          }
        />
        <Route
          path="van-dong/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT", "RESIDENT"]}>
              <DonationCampaignDetailPage />
            </Protected>
          }
        />
        {/* US-21, US-24, US-25, US-26, US-27 */}
        <Route
          path="thong-bao"
          element={
            <Protected roles={["RESIDENT"]}>
              <MyNotificationsPage />
            </Protected>
          }
        />
        <Route
          path="chuyen-khoan"
          element={
            <Protected roles={["RESIDENT"]}>
              <PaymentInfoPage />
            </Protected>
          }
        />
        <Route
          path="thong-bao-da-gui"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <NotificationsPage />
            </Protected>
          }
        />
        <Route
          path="thong-bao-da-gui/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <NotificationBatchDetailPage />
            </Protected>
          }
        />
        <Route
          path="tai-khoan-ngan-hang"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <BankConfigPage />
            </Protected>
          }
        />
        {/* US-29, US-33, US-34, US-35, US-36, US-37 */}
        <Route
          path="thu-ho"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <UtilityChargesPage />
            </Protected>
          }
        />
        <Route
          path="gop-y"
          element={
            <Protected roles={["RESIDENT"]}>
              <FeedbackPage key="mine" />
            </Protected>
          }
        />
        <Route
          path="gop-y/:id"
          element={
            <Protected roles={["RESIDENT"]}>
              <FeedbackDetailPage key="mine-detail" />
            </Protected>
          }
        />
        <Route
          path="sua-chua"
          element={
            <Protected roles={["RESIDENT"]}>
              <RepairRequestsPage key="mine" />
            </Protected>
          }
        />
        <Route
          path="sua-chua/:id"
          element={
            <Protected roles={["RESIDENT"]}>
              <RepairRequestDetailPage key="mine-detail" />
            </Protected>
          }
        />
        <Route
          path="quan-ly-sua-chua"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <RepairRequestsPage key="management" management />
            </Protected>
          }
        />
        <Route
          path="quan-ly-sua-chua/:id"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <RepairRequestDetailPage key="management-detail" management />
            </Protected>
          }
        />
        <Route
          path="gui-xe"
          element={
            <Protected roles={["RESIDENT"]}>
              <VehiclesPage key="mine" />
            </Protected>
          }
        />
        <Route
          path="quan-ly-gui-xe"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <VehiclesPage key="management" management />
            </Protected>
          }
        />
        <Route
          path="quan-ly-gop-y"
          element={
            <Protected roles={["BQT"]}>
              <FeedbackPage key="management" management />
            </Protected>
          }
        />
        <Route
          path="quan-ly-gop-y/:id"
          element={
            <Protected roles={["BQT"]}>
              <FeedbackDetailPage key="management-detail" management />
            </Protected>
          }
        />
        <Route
          path="tong-quan-thu-phi"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <FeeDashboardPage />
            </Protected>
          }
        />
        <Route
          path="bao-cao-thu-phi"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <FeeReportPage />
            </Protected>
          }
        />
        <Route
          path="van-dong/:id/thong-ke"
          element={
            <Protected roles={["BQT", "ACCOUNTANT"]}>
              <DonationStatisticsPage />
            </Protected>
          }
        />
        <Route
          path="bao-cao-cu-tru"
          element={
            <Protected roles={["AUTHORITY", "BQT"]}>
              <ResidenceReportPage />
            </Protected>
          }
        />
      </Route>
      <Route
        path="*"
        element={<Navigate replace to={token ? "/" : "/dang-nhap"} />}
      />
    </Routes>
  );
}
