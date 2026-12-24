import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { deleteAd } from "../requests/delete";

export const useDeleteAd = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const result = useMutation({
    mutationFn: async (userId: string) =>
      await deleteAd(userId, getAuthHeader()),
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["allUnverifiedAds"],
      });
    },
  });

  return {
    ...result,
  };
};
