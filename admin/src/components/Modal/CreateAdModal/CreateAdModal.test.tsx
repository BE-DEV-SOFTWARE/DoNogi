import { render } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { CreateAdModal } from "./CreateAdModal";

describe("CreateAdModal component", () => {
  it("matches snapshot", () => {
    const result = render(<CreateAdModal />);

    expect(result).toMatchSnapshot();
  });
});
