import { format, isValid } from "date-fns";

// Shown in the local time of the moderator, without seconds
export const formatDateTime = (value: string) => {
  const date = new Date(value);
  return isValid(date) ? format(date, "d MMM yyyy, HH:mm") : value;
};
