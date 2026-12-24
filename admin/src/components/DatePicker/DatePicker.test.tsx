import { render, screen, userEvent } from "@/test/utils";
import { format } from "date-fns";
import { describe, expect, it, vi } from "vitest";
import { DatePicker } from "./DatePicker";

const mockData = {
  onChange: vi.fn(),
  value: new Date("2023-12-18T13:21:08.096Z"),
};

const ARBITRARY_DAY_OF_THE_MONTH = "22";

describe("DatePicker component", () => {
  it("matches the snapshot", () => {
    const result = render(<DatePicker {...mockData} />);

    expect(result).toMatchSnapshot();
  });

  it("displays date when provided", () => {
    render(<DatePicker {...mockData} />);

    expect(screen.getByText(format(mockData.value, "PPP"))).toBeInTheDocument();
  });

  it("invokes onChange when clicked", async () => {
    const mockFn = vi.fn();

    render(<DatePicker onChange={mockFn} value={mockData.value} />);

    await userEvent.click(screen.getByRole("button"));
    await userEvent.click(screen.getByText(ARBITRARY_DAY_OF_THE_MONTH));
    expect(mockFn).toHaveBeenCalled();
  });
});
