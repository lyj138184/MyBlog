import dayjs from "dayjs";

/**
 * Format datetime string into poetize friendly style.
 */
export function formatDate(value?: string | Date | number, pattern = "YYYY-MM-DD HH:mm") {
  if (!value) return "";
  return dayjs(value).format(pattern);
}

export function formatDateOnly(value?: string | Date | number, pattern = "YYYY-MM-DD") {
  if (!value) return "";
  return dayjs(value).format(pattern);
}
