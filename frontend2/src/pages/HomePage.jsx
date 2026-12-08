import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowUpRight,
  Bell,
  Building2,
  CircleUserRound,
  ShieldCheck,
  UsersRound,
  Search,
  Receipt,
  CalendarDays,
  ChartPie,
  FileSearch,
  HandCoins,
  HandHeart,
  Megaphone,
  QrCode,
  ReceiptText,
  Wallet,
  ChartColumn,
  ClipboardList,
  FileBarChart,
  MessageSquareText,
  MessagesSquare,
  Plug,
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import { PageHeader, Panel } from "../components/UI";
export default function HomePage() {
  const { user, hasRole } = useAuth();
  const managed = hasRole("BQT") || hasRole("ACCOUNTANT");
  const links = [
    ...(hasRole("RESIDENT")
      ? [
          {
            to: "/ho-cua-toi",
            title: "Hộ của tôi",
            desc: "Xem thành viên, đề nghị sửa thông tin và khai báo cư trú.",
            icon: Building2,
          },
          {
            to: "/de-nghi",
            title: "Đề nghị của tôi",
            desc: "Theo dõi kết quả duyệt và rút lại đề nghị đang chờ.",
            icon: Receipt,
          },
          {
            to: "/thong-bao",
            title: "Thông báo",
            desc: "Xem thông báo phí, nhắc nợ và thông báo của Ban quản trị.",
            icon: Bell,
          },
          {
            to: "/chuyen-khoan",
            title: "Chuyển khoản & mã QR",
            desc: "Tài khoản nhận tiền, mã QR và cú pháp chuyển khoản của hộ.",
            icon: QrCode,
          },
          {
            to: "/cong-no-cua-toi",
            title: "Công nợ & nộp phí",
            desc: "Xem khoản phải thu, số còn nợ và lịch sử nộp phí của hộ.",
            icon: Wallet,
          },
          {
            to: "/van-dong",
            title: "Đợt vận động",
            desc: "Xem các đợt quyên góp tự nguyện của chung cư.",
            icon: HandHeart,
          },
          {
            to: "/gop-y",
            title: "Góp ý & đánh giá",
            desc: "Gửi ý kiến đóng góp, đánh giá dịch vụ vận hành tòa nhà.",
            icon: MessageSquareText,
          },
        ]
      : []),
    ...(hasRole("AUTHORITY")
      ? [
          {
            to: "/tra-cuu-cu-tru",
            title: "Tra cứu cư trú",
            desc: "Xác thực thông tin cư trú của công dân và hộ gia đình.",
            icon: FileSearch,
          },
          {
            to: "/bao-cao-cu-tru",
            title: "Báo cáo dân cư",
            desc: "Số người cư trú theo hộ, tầng phục vụ quản lý cư trú, PCCC.",
            icon: ClipboardList,
          },
        ]
      : []),
    ...(hasRole("BQT")
      ? [
          {
            to: "/duyet-de-nghi",
            title: "Duyệt đề nghị",
            desc: "Xét duyệt chỉnh sửa thông tin, tạm vắng và tạm trú.",
            icon: ShieldCheck,
          },
        ]
      : []),
    ...(managed
      ? [
          {
            to: "/ho-gia-dinh",
            title: "Hộ gia đình",
            desc: "Tra cứu, xem thông tin hộ và chủ hộ.",
            icon: Building2,
          },
          {
            to: "/nhan-khau",
            title: "Nhân khẩu",
            desc: "Tra cứu trạng thái cư trú và thông tin thành viên.",
            icon: UsersRound,
          },
          {
            to: "/tim-kiem",
            title: "Tìm kiếm nhanh",
            desc: "Tìm hộ và cư dân theo tên, mã hộ hoặc căn hộ.",
            icon: Search,
          },
          {
            to: "/khoan-thu",
            title: "Danh mục khoản thu",
            desc: "Thiết lập đơn giá và tính thử phí từng hộ.",
            icon: Receipt,
          },
          {
            to: "/ky-thu",
            title: "Kỳ thu",
            desc: "Lập và kiểm tra danh sách khoản phải thu đầu kỳ.",
            icon: CalendarDays,
          },
          {
            to: "/thong-bao-da-gui",
            title: "Thông báo đã gửi",
            desc: "Phát thông báo phí, nhắc nợ và thông báo chung tới cư dân.",
            icon: Megaphone,
          },
          {
            to: "/thu-tien",
            title: "Thu tiền mặt",
            desc: "Ghi nhận cư dân nộp tiền tại quầy và lập phiếu thu.",
            icon: HandCoins,
          },
          {
            to: "/phieu-thu",
            title: "Phiếu thu",
            desc: "Tra cứu và in lại các phiếu thu đã lập.",
            icon: ReceiptText,
          },
          {
            to: "/cong-no",
            title: "Theo dõi công nợ",
            desc: "Hộ đã nộp, chưa nộp và nợ quá hạn theo từng kỳ.",
            icon: ChartPie,
          },
          {
            to: "/van-dong",
            title: "Đợt vận động",
            desc: "Quản lý quyên góp tự nguyện và ghi nhận đóng góp.",
            icon: HandHeart,
          },
          {
            to: "/thu-ho",
            title: "Thu hộ điện, nước",
            desc: "Nhập tiền điện, nước, internet, gửi xe thu hộ theo kỳ.",
            icon: Plug,
          },
          {
            to: "/tong-quan-thu-phi",
            title: "Tổng quan thu phí",
            desc: "Đã thu, còn thiếu, tỷ lệ hoàn thành theo kỳ, tháng, năm.",
            icon: ChartColumn,
          },
          {
            to: "/bao-cao-thu-phi",
            title: "Báo cáo thu phí",
            desc: "Lập bảng kê, báo cáo thu phí và xuất Excel/PDF.",
            icon: FileBarChart,
          },
          {
            to: "/gop-y",
            title: "Góp ý & đánh giá",
            desc: "Gửi ý kiến đóng góp, đánh giá dịch vụ vận hành tòa nhà.",
            icon: MessageSquareText,
          },
        ]
      : []),
    ...(hasRole("BQT")
      ? [
          {
            to: "/tai-khoan",
            title: "Tài khoản & phân quyền",
            desc: "Cấp và quản lý quyền truy cập hệ thống.",
            icon: ShieldCheck,
          },
          {
            to: "/quan-ly-gop-y",
            title: "Quản lý góp ý",
            desc: "Xem, phản hồi góp ý và theo dõi mức độ hài lòng.",
            icon: MessagesSquare,
          },
          {
            to: "/bao-cao-cu-tru",
            title: "Báo cáo dân cư",
            desc: "Số người cư trú theo hộ, tầng phục vụ quản lý cư trú, PCCC.",
            icon: ClipboardList,
          },
        ]
      : []),
    {
      to: "/ho-so",
      title: "Hồ sơ cá nhân",
      desc: "Cập nhật thông tin và đổi mật khẩu.",
      icon: CircleUserRound,
    },
  ].filter(
    (item, index, all) => all.findIndex((x) => x.to === item.to) === index,
  );
  return (
    <>
      <PageHeader title={`Xin chào, ${user?.fullName || user?.username}!`} />
      <Panel title="Truy cập nhanh">
        <div className="quick-grid">
          {links.map(({ to, title, desc, icon: Icon }) => (
            <Link key={to} to={to} className="quick-card">
              <div className="quick-icon">
                <Icon size={23} />
              </div>
              <strong>{title}</strong>
              <p>{desc}</p>
              <ArrowUpRight size={18} className="quick-arrow" />
            </Link>
          ))}
        </div>
      </Panel>
      {!managed && (
        <p className="info-inline">
          Bạn có thể xem, cập nhật hồ sơ cá nhân và đổi mật khẩu tại mục Hồ sơ
          cá nhân.
        </p>
      )}
    </>
  );
}
