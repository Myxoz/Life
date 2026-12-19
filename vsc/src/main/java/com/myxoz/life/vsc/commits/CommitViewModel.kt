package com.myxoz.life.vsc.commits

import androidx.lifecycle.ViewModel
import com.myxoz.life.storage.interfaces.CommitsInterface

class CommitViewModel(commitsInterface: CommitsInterface, sha: String): ViewModel() {
    internal val commit = commitsInterface.getCommit(sha)
}