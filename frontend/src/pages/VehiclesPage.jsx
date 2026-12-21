import React, { useState } from "react";
import { Car } from "lucide-react";
import { meVehicleApi, vehicleApi } from "../api/services";
import { StatGrid } from "../components/Finance";
import {
  VehicleForm,
  VehicleReviewModal,
  VehicleStatus,
} from "../components/ServiceBits";
import {
  Alert,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import {
  vehicleStatusLabel,
  vehicleTransitions,
  vehicleTypeLabel,
} from "../utils/services";
import { money } from "../utils/supplement";
import useResource from "../utils/useResource";

const fee = (v) => (v == null ? "Chưa cấu hình" : money(v));

const options = (labels, all) => [
  <option key="" value="">
    {all}
  </option>,
  ...Object.entries(labels).map(([v, l]) => (
    <option key={v} value={v}>
      {l}
    </option>
  )),
];

function VehicleCell({ v }) {
  return (
    <td>
      {v.licensePlate || "Không biển số"}
      <small className="cell-note">
        {vehicleTypeLabel[v.vehicleType] || v.vehicleType}
        {v.brand && ` · ${v.brand}`}
        {v.color && ` · ${v.color}`}
      </small>
    </td>
  );
}

function StatusCell({ v }) {
  return (
    <td>
      <VehicleStatus status={v.status} />
      {v.reviewNote && <small className="cell-note">{v.reviewNote}</small>}
    </td>
  );
}

/** US-30 AC1/AC3/AC4: phương tiện, chỗ để xe và mức phí của hộ đang đăng nhập. */
function MyVehicles() {
  const { data, loading, error, reload } = useResource(
    (signal) => meVehicleApi.mine({ signal }),
    [],
  );
  const [creating, setCreating] = useState(false);
  const [notice, setNotice] = useState("");
  const [failure, setFailure] = useState("");
  const [busyId, setBusyId] = useState(null);
  async function cancel(v) {
    const label = v.licensePlate || vehicleTypeLabel[v.vehicleType];
    if (
      !window.confirm(
        v.status === "ACTIVE"
          ? `Ngừng gửi xe ${label}?`
          : `Hủy đăng ký gửi xe ${label}?`,
      )
    )
      return;
    setBusyId(v.id);
    setFailure("");
    try {
      await meVehicleApi.cancel(v.id);
      setNotice(`Đã hủy đăng ký gửi xe ${label}.`);
      reload();
    } catch (err) {
      setFailure(err.message);
    } finally {
      setBusyId(null);
    }
  }
  const vehicles = data?.vehicles || [];
  const active = vehicles.filter((v) => v.status === "ACTIVE").length;
  const pending = vehicles.filter((v) => v.status === "PENDING").length;
  return (
    <>
      <PageHeader
        title="Gửi xe"
        description="Phương tiện, chỗ để xe và phí gửi xe hằng tháng của hộ bạn."
        actions={
          <button className="btn btn-primary" onClick={() => setCreating(true)}>
            <Car size={16} /> Đăng ký gửi xe
          </button>
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <Alert onClose={failure ? () => setFailure("") : undefined}>
        {failure}
      </Alert>
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading || !data ? (
        <LoadState />
      ) : (
        <>
          <StatGrid
            columns={4}
            items={[
              {
                label: "Phí gửi xe hằng tháng",
                value: money(data.monthlyFeeTotal || 0),
                note: `${active} xe đang gửi · ${pending} chờ duyệt`,
                tone: "green",
              },
              ...Object.entries(vehicleTypeLabel).map(([type, label]) => ({
                label: `Đơn giá ${label.toLowerCase()} / tháng`,
                value: fee(data.rates?.[type]),
              })),
            ]}
          />
          <section className="panel">
            {vehicles.length === 0 ? (
              <EmptyState
                title="Chưa có phương tiện"
                description="Hộ của bạn chưa đăng ký gửi xe nào."
              />
            ) : (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Phương tiện</th>
                      <th>Chỗ để xe</th>
                      <th className="num">Phí tháng</th>
                      <th>Ngày đăng ký</th>
                      <th>Trạng thái</th>
                      <th aria-label="Thao tác" />
                    </tr>
                  </thead>
                  <tbody>
                    {vehicles.map((v) => (
                      <tr key={v.id}>
                        <VehicleCell v={v} />
                        <td>{v.parkingSlot || "—"}</td>
                        <td className="num">{fee(v.monthlyFee)}</td>
                        <td>{formatDateTime(v.createdAt)}</td>
                        <StatusCell v={v} />
                        <td>
                          {["PENDING", "ACTIVE"].includes(v.status) && (
                            <button
                              className="btn btn-ghost"
                              disabled={busyId === v.id}
                              onClick={() => cancel(v)}
                            >
                              {v.status === "ACTIVE" ? "Ngừng gửi" : "Hủy"}
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
      {creating && (
        <VehicleForm
          onClose={() => setCreating(false)}
          onSaved={() => {
            setCreating(false);
            setNotice("Đã gửi đăng ký gửi xe, chờ Ban quản trị xác nhận.");
            reload();
          }}
        />
      )}
    </>
  );
}

/** US-28, US-30: Ban quản trị / Kế toán xem phương tiện của mọi hộ và duyệt đăng ký. */
function ManageVehicles() {
  const [filters, setFilters] = useState({
    status: "",
    vehicleType: "",
    keyword: "",
  });
  const [page, setPage] = useState(1);
  const [reviewing, setReviewing] = useState(null);
  const [notice, setNotice] = useState("");
  const { data, loading, error, reload } = useResource(
    (signal) =>
      vehicleApi.list(
        {
          status: filters.status,
          vehicleType: filters.vehicleType,
          keyword: filters.keyword.trim(),
          page,
          size: 20,
        },
        { signal },
      ),
    [filters, page],
    { delay: 250 },
  );
  const filter = (k, v) => {
    setFilters({ ...filters, [k]: v });
    setPage(1);
  };
  return (
    <>
      <PageHeader
        title="Quản lý đăng ký gửi xe"
        description="Duyệt đăng ký gửi xe của cư dân, xếp chỗ để xe và theo dõi phương tiện của từng hộ."
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <section className="panel">
        <div className="filter-bar">
          <input
            aria-label="Tìm phương tiện"
            placeholder="Biển số, mã hộ, căn hộ hoặc chỗ để xe"
            value={filters.keyword}
            onChange={(e) => filter("keyword", e.target.value)}
          />
          <select
            aria-label="Lọc trạng thái"
            value={filters.status}
            onChange={(e) => filter("status", e.target.value)}
          >
            {options(vehicleStatusLabel, "Tất cả trạng thái")}
          </select>
          <select
            aria-label="Lọc loại xe"
            value={filters.vehicleType}
            onChange={(e) => filter("vehicleType", e.target.value)}
          >
            {options(vehicleTypeLabel, "Tất cả loại xe")}
          </select>
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Chưa có đăng ký gửi xe"
            description="Chưa có phương tiện nào phù hợp với bộ lọc."
          />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Phương tiện</th>
                    <th>Hộ / căn hộ</th>
                    <th>Chỗ để xe</th>
                    <th className="num">Phí tháng</th>
                    <th>Ngày đăng ký</th>
                    <th>Trạng thái</th>
                    <th aria-label="Thao tác" />
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((v) => (
                    <tr key={v.id}>
                      <VehicleCell v={v} />
                      <td>
                        {v.household?.householdCode}
                        <small className="cell-note">
                          {v.household?.apartmentNo}
                          {v.requestedByName && ` · ${v.requestedByName}`}
                        </small>
                      </td>
                      <td>{v.parkingSlot || "—"}</td>
                      <td className="num">{fee(v.monthlyFee)}</td>
                      <td>{formatDateTime(v.createdAt)}</td>
                      <StatusCell v={v} />
                      <td>
                        {vehicleTransitions(v.status).length > 0 && (
                          <button
                            className="btn btn-secondary"
                            onClick={() => setReviewing(v)}
                          >
                            Xử lý
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onChange={setPage}
            />
          </>
        )}
      </section>
      {reviewing && (
        <VehicleReviewModal
          vehicle={reviewing}
          onClose={() => setReviewing(null)}
          onSaved={() => {
            setReviewing(null);
            setNotice("Đã cập nhật đăng ký gửi xe.");
            reload();
          }}
        />
      )}
    </>
  );
}

export default function VehiclesPage({ management = false }) {
  return management ? <ManageVehicles /> : <MyVehicles />;
}
