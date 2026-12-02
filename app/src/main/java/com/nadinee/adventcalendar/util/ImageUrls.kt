package com.nadinee.adventcalendar.util

import androidx.annotation.DrawableRes
import com.nadinee.adventcalendar.R

object StitchImages {
    const val WELCOME_COTTAGE_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBWG0lbtvYUuh3Y7vURE-JkHFl84RGckDIvxO5xKa5ivvlJ8KmJtZlnG4o7vAKxjIq5XSOJnyRZh_DjVXmsjRCG3EUfGq8qY8KSRI8Y07KIFHIFDhQDi24isDegpus_U55qWJddzUCN-h9wUBnLrxd49TWt313Cz96NWQRCzMYAIXFKonGMDvl5LHrULY-uStKpUOX51tkmo5t09geQDzugHS2PPoMEexXq8dHGUx8"

    const val DAY_SURPRISE_COCOA_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuCJQRWKVGafOUUziE7Ly8WdyROJzj0yX3Uv-u1NYYzi8rkGyJwM_M9T4gjgKot0gvuqpYnBhM42xVVjTBxg3HYE5ReoWDmsdVAJW8Y-OGhXi6lcqNX2DAsbcHVph1TUa81N2SkSgvfFgJSwUhWsMaLyQDdq9PGG_xidCNfmaK-PLPLBLqDmksdk6S_SwcwXWR2bjLicIKUxwwsF_EXEcNdZTqsrwF4CEyppawem42U"

    const val GINGERBREAD_MODAL_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuD9LAc9VO1Z6cVOk21IKAa_Gh_b-zomW7BAO7XF4y6TshPmsSIvMFABHOFWqy-Lw-ux-MAv2PHvDrvxh-5bkKL20-HU_ir5Qle9tNy4G2v3k4MC4OEZLJLU2fFzyl7ycSjAa7Yc0DYKT6GdImfMhJ0TQqSCERhycSV8N1TBcWeE5PFQ1VJ5s_kDfcYqyM_sE2RitnfzLZWLDz3__Zd5KhZr6vWk1ntPO_-gdhswidA"

    const val QUIZ_RENAISSANCE_TREE_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDxAdE1_be-9549xOQIRs2D7RmVc7v-UUylVjkwC9AWRa7Ft_I-DzthJDKcp7WSHpFtt1pkTrK-vVtJbGRRD306yjJniO2cHIOPBs15XCv-8eUYUy_4GimTenvl85I_VAr7JUHNFZCdnucOzGkEC-L3CichcyyzXlQHWYBl-BwCgTLBOq7gCS-mJeafy4-kPBrcp4SNe9MhDeWjBItvRkVMbWQ_v-yJdrVFt-m73qo"

    const val PROGRESS_NORDIC_WINDOW_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDc0-tGnuKNwwkIRqDEiHhQ0bjLzwu787j6HSDHA1Wy-wegb4Xu6BlZG6l9p3mGEPp7SBC9Y5jr0nmS28AgbsTOL72uAc1HwAkYr4XmQPTedbEN1dRZD9APpaN-3y8nnVgg4uQqECF3r2VMmzdXluF3bWPbqBIYdqbyeIbPPF1x8sZ6cc-5o4z1NWMUJQzu9QEslUf1CqEImPjP_1qpNSVqqP3Eo1tTcm-q_xP_wxk"

    @DrawableRes
    fun fallbackForUrl(url: String): Int =
        when (url) {
            WELCOME_COTTAGE_URL -> R.drawable.img_cozy_cottage
            DAY_SURPRISE_COCOA_URL, GINGERBREAD_MODAL_URL -> R.drawable.img_hot_chocolate
            QUIZ_RENAISSANCE_TREE_URL -> R.drawable.img_christmas_room
            PROGRESS_NORDIC_WINDOW_URL -> R.drawable.img_nordic_window
            else -> R.drawable.img_cozy_cottage
        }
}
