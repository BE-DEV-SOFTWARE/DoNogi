import { useMutation } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { deleteAdPicture } from "../requests/delete";

export const useDeleteAdPicture = () => {
  const getAuthHeader = useAuthHeader();

  const result = useMutation({
    mutationFn: async (pictureUrl: string) =>
      await deleteAdPicture(pictureUrl, getAuthHeader()),
  });

  return {
    ...result,
  };
};
