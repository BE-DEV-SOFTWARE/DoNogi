import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { deleteUser } from "../requests/delete";

export const useDeleteUser = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const result = useMutation({
    mutationFn: async (userId: string) =>
      await deleteUser(userId, getAuthHeader()),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["usersList"] });
    },
  });

  return {
    ...result,
  };
};
