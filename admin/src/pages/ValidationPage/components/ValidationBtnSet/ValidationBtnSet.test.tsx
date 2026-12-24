import { noop } from "@/helpers/functions";
import { render } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { ValidationBtnSet } from "./ValidationBtnSet";
import { mockAdObject } from "@/test/helpers";

describe("AdInfoCard component", () => {
  it("matches snapshot", () => {
    const result = render(
      <ValidationBtnSet
        onAcceptClick={noop}
        onRefuseClick={noop}
        disabled={false}
        adData={mockAdObject}
      />,
    );

    expect(result).toMatchSnapshot();
  });
});
