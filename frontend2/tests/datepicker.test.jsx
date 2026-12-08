import React, { useState } from "react";
import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import DatePicker, { DayOfMonthPicker } from "../src/components/DatePicker";
import { Field, Modal, TextInput } from "../src/components/UI";

function Harness({ type = "date", initial = "", min, max }) {
  const [val, setVal] = useState(initial);
  return (
    <div>
      <Field name="testDate" label="Ngày kiểm thử">
        <TextInput
          name="testDate"
          type={type}
          min={min}
          max={max}
          value={val}
          onChange={(e) => setVal(e.target.value)}
        />
      </Field>
      <output data-testid="iso-val">{val}</output>
    </div>
  );
}

describe("DatePicker calendar popup", () => {
  it("opens calendar popup on click, picks a date, formats dd/mm/yyyy and emits ISO", () => {
    render(<Harness initial="2026-05-10" />);
    const input = screen.getByLabelText("Ngày kiểm thử");
    expect(input.value).toBe("10/05/2026");

    fireEvent.click(input);
    expect(screen.getByRole("dialog", { name: "Chọn ngày" })).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: "15" }));
    expect(screen.getByTestId("iso-val").textContent).toBe("2026-05-15");
    expect(input.value).toBe("15/05/2026");
    expect(screen.queryByRole("dialog", { name: "Chọn ngày" })).toBeNull();
  });

  it("disables dates outside min/max bounds", () => {
    render(
      <Harness initial="2026-05-10" min="2026-05-05" max="2026-05-20" />,
    );
    fireEvent.click(screen.getByLabelText("Ngày kiểm thử"));
    const day3 = screen
      .getAllByRole("button", { name: "3" })
      .find((b) => !b.classList.contains("outside"));
    const day25 = screen
      .getAllByRole("button", { name: "25" })
      .find((b) => !b.classList.contains("outside"));
    const day12 = screen
      .getAllByRole("button", { name: "12" })
      .find((b) => !b.classList.contains("outside"));
    expect(day3).toBeDisabled();
    expect(day25).toBeDisabled();
    expect(day12).not.toBeDisabled();
  });

  it("accepts both dd/mm/yyyy and yyyy-mm-dd text input", () => {
    render(<Harness />);
    const input = screen.getByLabelText("Ngày kiểm thử");
    fireEvent.change(input, { target: { value: "09/11/2025" } });
    expect(screen.getByTestId("iso-val").textContent).toBe("2025-11-09");
    fireEvent.change(input, { target: { value: "2024-02-29" } });
    expect(screen.getByTestId("iso-val").textContent).toBe("2024-02-29");
  });

  it("closes only the calendar popup on Escape inside a Modal", () => {
    const closeModal = vi.fn();
    render(
      <Modal title="Biểu mẫu" onClose={closeModal}>
        <DatePicker name="modalDate" aria-label="Ngày trong modal" value="2026-05-10" onChange={() => {}} />
      </Modal>,
    );
    fireEvent.click(screen.getByLabelText("Ngày trong modal"));
    expect(screen.getByRole("dialog", { name: "Chọn ngày" })).toBeTruthy();

    fireEvent.keyDown(window, { key: "Escape" });
    expect(screen.queryByRole("dialog", { name: "Chọn ngày" })).toBeNull();
    expect(closeModal).not.toHaveBeenCalled();
  });

  it("opens month popup for type='month' and emits YYYY-MM", () => {
    render(<Harness type="month" initial="2026-03" />);
    const input = screen.getByLabelText("Ngày kiểm thử");
    expect(input.value).toBe("03/2026");

    fireEvent.click(input);
    expect(screen.getByRole("dialog", { name: "Chọn tháng" })).toBeTruthy();
    fireEvent.click(screen.getByRole("button", { name: "Thg 8" }));
    expect(screen.getByTestId("iso-val").textContent).toBe("2026-08");
    expect(input.value).toBe("08/2026");
  });

  it("opens 1-28 day-of-month popup and emits selected day", () => {
    function DayHarness() {
      const [day, setDay] = useState("10");
      return (
        <div>
          <Field name="dueDay" label="Hạn nộp (ngày trong tháng)">
            <DayOfMonthPicker
              name="dueDay"
              value={day}
              onChange={(e) => setDay(e.target.value)}
            />
          </Field>
          <output data-testid="day-val">{day}</output>
        </div>
      );
    }
    render(<DayHarness />);
    const input = screen.getByLabelText("Hạn nộp (ngày trong tháng)");
    expect(input.value).toBe("Ngày 10");

    fireEvent.click(input);
    expect(
      screen.getByRole("dialog", { name: "Chọn ngày trong tháng" }),
    ).toBeTruthy();
    expect(screen.queryByRole("button", { name: "29" })).toBeNull();

    fireEvent.click(screen.getByRole("button", { name: "15" }));
    expect(screen.getByTestId("day-val").textContent).toBe("15");
    expect(input.value).toBe("Ngày 15");
    expect(
      screen.queryByRole("dialog", { name: "Chọn ngày trong tháng" }),
    ).toBeNull();
  });
});
