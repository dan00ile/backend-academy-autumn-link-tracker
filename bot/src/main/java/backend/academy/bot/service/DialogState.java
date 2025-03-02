package backend.academy.bot.service;

enum DialogState {
    NONE,
    WAITING_FOR_TRACK_LINK,
    WAITING_FOR_TAGS,
    WAITING_FOR_FILTERS,
    WAITING_FOR_UNTRACK_LINK
}
