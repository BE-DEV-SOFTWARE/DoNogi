import { render } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { ButtonSection } from "./ButtonSection";
import { Dialog } from "@/components/ui/dialog";
import { noop } from "lodash";

describe("ButtonSection component", () => {
  it("matches snapshot", () => {
    const result = render(
      <Dialog>
        <ButtonSection setIsOpen={noop} />
      </Dialog>,
    );

    expect(result).toMatchSnapshot();
  });
});
