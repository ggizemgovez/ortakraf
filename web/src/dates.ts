/** Dates travel as yyyy-mm-dd text; they are days, not moments, so no time zone is involved. */
const display = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short', year: 'numeric', timeZone: 'UTC' })

export const formatDate = (isoDay: string) => display.format(new Date(`${isoDay}T00:00:00Z`))

/** Today in Türkiye as yyyy-mm-dd, the same "today" the server uses. */
export const today = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Europe/Istanbul' }).format(new Date())
