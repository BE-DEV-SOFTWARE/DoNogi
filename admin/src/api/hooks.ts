import {
  QueryKey,
  useInfiniteQuery,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { toast } from "react-toastify";
import {
  archiveAd,
  archiveUser,
  deleteAdPicture,
  getAds,
  getCoordinates,
  getUnverifiedAds,
  getUsers,
  postAd,
  postAdPictures,
  putAd,
  putUser,
  verifyAd,
} from "./requests";
import { AdInput, Page, UserUpdate } from "./types";

const ADS = ["ads"];
const USERS = ["users"];

const usePages = <T>(
  queryKey: QueryKey,
  getPage: (page: number) => Promise<Page<T>>,
) => {
  const { data, ...query } = useInfiniteQuery({
    queryKey,
    queryFn: ({ pageParam }) => getPage(pageParam),
    initialPageParam: 1,
    getNextPageParam: (lastPage, _pages, page) =>
      lastPage.hasNextPage ? page + 1 : null,
  });
  return { ...query, data: data?.pages.flatMap((page) => page.data) };
};

/** A mutation that reloads the lists it changes. */
const useChange = <Input, Output>(
  queryKey: QueryKey,
  mutationFn: (input: Input) => Promise<Output>,
  message?: string,
) => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => {
      if (message) toast.success(message);
      return queryClient.invalidateQueries({ queryKey });
    },
  });
};

export const useUsers = () => usePages(USERS, getUsers);

export const useUpdateUser = () =>
  useChange(
    USERS,
    ({ id, ...user }: UserUpdate & { id: string }) => putUser(id, user),
    "User updated!",
  );

export const useArchiveUser = () => useChange(USERS, archiveUser);

export const useAds = () => usePages([...ADS, "all"], getAds);

export const useUnverifiedAds = () =>
  useQuery({ queryKey: [...ADS, "unverified"], queryFn: getUnverifiedAds });

const upload = async (id: string, files: File[]) => {
  if (files.length) await postAdPictures(id, files);
};

export const useCreateAd = () =>
  useChange(
    ADS,
    async ({ ad, files }: { ad: AdInput; files: File[] }) => {
      const { id } = await postAd(ad);
      await upload(id, files);
    },
    "Ad created!",
  );

export const useUpdateAd = () =>
  useChange(
    ADS,
    async ({ id, ad, files }: { id: string; ad: AdInput; files: File[] }) => {
      await putAd(id, ad);
      await upload(id, files);
    },
    "Ad updated!",
  );

export const useVerifyAd = () => useChange(ADS, verifyAd, "Ad published!");

export const useArchiveAd = () => useChange(ADS, archiveAd);

export const useDeleteAdPicture = () =>
  useChange(ADS, ({ id, url }: { id: string; url: string }) =>
    deleteAdPicture(id, url),
  );

export const useCoordinates = (address: string) =>
  useQuery({
    queryKey: ["coordinates", address],
    queryFn: () => getCoordinates(address),
    enabled: address.length > 3,
    staleTime: Infinity,
  });
