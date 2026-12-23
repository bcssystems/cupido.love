export function getCookie(name: string): string | null {
  const encodedName = `${encodeURIComponent(name)}=`
  const cookie = document.cookie.split('; ').find((item) => item.startsWith(encodedName))
  return cookie ? decodeURIComponent(cookie.slice(encodedName.length)) : null
}

export function getCsrfToken() {
  return getCookie('XSRF-TOKEN')
}
