package com.example.todoslosdioses.data.cloudinary

object CloudinaryConfig {
    const val CLOUD_NAME = "iittyevh"
    const val UPLOAD_PRESET = "android_compose"
    const val FOLDER = "app/perfiles"
    const val SAMPLE_IMAGE_URL = "https://res.cloudinary.com/iittyevh/image/upload/v1793659289/0e6eaa94ab71d91b7d0f1dea83d49f61.jpg"

    val uploadUrl: String
        get() = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
}