package io.github.lgm_enterprises.boomspray.data

/** Small settings the first-launch tutorial keeps between app runs. */
interface TutorialPrefs {
    /** True once the tutorial has been finished or skipped. */
    var seen: Boolean

    /** The temporary example job, while the tutorial is running. */
    var demoJobId: Long?

    /** The job that was open before the tutorial started, to return to afterwards. */
    var returnJobId: Long?
}
