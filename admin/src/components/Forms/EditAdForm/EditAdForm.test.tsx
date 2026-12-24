import * as requests from "@/api/requests";
import { Dialog } from "@/components/ui/dialog";
import { mockAdObject } from "@/test/helpers";
import { render, screen, userEvent } from "@/test/utils";
import { beforeEach, expect, it, vi } from "vitest";
import { EditAdForm } from "./EditAdForm";

vi.mock("@/api/requests");
beforeEach(() => {
  vi.clearAllMocks();
  URL.createObjectURL = () => "blob:";
  URL.revokeObjectURL = () => {};
});

const setup = () => {
  const setIsOpen = vi.fn();
  render(
    <Dialog>
      <EditAdForm {...mockAdObject} setIsOpen={setIsOpen} />
    </Dialog>,
  );
  return setIsOpen;
};

it("saves the ad without sending the existing photos again", async () => {
  const setIsOpen = setup();
  await userEvent.click(screen.getByText("Save"));
  await vi.waitFor(() => expect(setIsOpen).toHaveBeenCalledWith(false));
  const [id, ad] = vi.mocked(requests.putAd).mock.calls[0];
  expect(id).toBe(mockAdObject.id);
  expect(ad.coordinates).toEqual(mockAdObject.coordinates);
  expect(requests.postAdPictures).not.toHaveBeenCalled();
});

it("sends the new photos", async () => {
  setup();
  const file = new File(["a"], "a.jpg", { type: "image/jpeg" });
  await userEvent.upload(screen.getByLabelText("Photos"), file);
  await userEvent.click(screen.getByText("Save"));
  await vi.waitFor(() =>
    expect(requests.postAdPictures).toHaveBeenCalledWith(mockAdObject.id, [
      file,
    ]),
  );
});
