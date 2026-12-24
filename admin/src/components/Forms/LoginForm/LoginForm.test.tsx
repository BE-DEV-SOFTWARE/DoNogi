import { noop } from "@/helpers/functions";
import { render, screen, userEvent } from "@/test/utils";
import { describe, expect, it, vi } from "vitest";
import { LoginForm } from "./LoginForm";

describe("LoginForm component", () => {
  it("matches snapshot", () => {
    const result = render(<LoginForm onFormSubmit={noop} />);

    expect(result).toMatchSnapshot();
  });

  it("submits the correct data", async () => {
    const mockOnSubmit = vi.fn();
    render(<LoginForm onFormSubmit={mockOnSubmit} />);

    const emailInput = screen.getByLabelText("Email");
    const passwordInput = screen.getByLabelText("Password");
    const btn = screen.getByRole("button");

    await userEvent.type(emailInput, "mateus@gmail.com");
    await userEvent.type(passwordInput, "Admin123");

    await userEvent.click(btn);

    expect(mockOnSubmit).toHaveBeenCalledWith({
      email: "mateus@gmail.com",
      password: "Admin123",
    });
  });

  it("validates both required fields", async () => {
    const mockOnSubmit = vi.fn();
    render(<LoginForm onFormSubmit={mockOnSubmit} />);

    const btn = screen.getByRole("button");

    await userEvent.click(btn);

    expect(mockOnSubmit).not.toHaveBeenCalled();
    expect(screen.getByText("Email is required")).toBeInTheDocument();
    expect(screen.getByText("Password is required")).toBeInTheDocument();
  });

  it("validates email field", async () => {
    const mockOnSubmit = vi.fn();
    render(<LoginForm onFormSubmit={mockOnSubmit} />);

    const emailInput = screen.getByLabelText("Email");
    const btn = screen.getByRole("button");

    await userEvent.type(emailInput, "mateus@gmail.com");
    await userEvent.click(btn);

    expect(mockOnSubmit).not.toHaveBeenCalled();
    expect(screen.queryByText("Email is required")).not.toBeInTheDocument();
    expect(screen.getByText("Password is required")).toBeInTheDocument();
  });

  it("validates password field", async () => {
    const mockOnSubmit = vi.fn();
    render(<LoginForm onFormSubmit={mockOnSubmit} />);

    const passwordInput = screen.getByLabelText("Password");
    const btn = screen.getByRole("button");

    await userEvent.type(passwordInput, "mateus@gmail.com");
    await userEvent.click(btn);

    expect(mockOnSubmit).not.toHaveBeenCalled();
    expect(screen.queryByText("Password is required")).not.toBeInTheDocument();
    expect(screen.getByText("Email is required")).toBeInTheDocument();
  });
});
