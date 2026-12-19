package com.myxoz.life.vsc.singlerepo

import androidx.lifecycle.ViewModel
import com.myxoz.life.storage.interfaces.CommitsInterface

class RepoViewModel(
    commitsInterface: CommitsInterface,
    repoName: String
): ViewModel() {
    internal val allCommits = commitsInterface.getAllCommitsFor(repoName)
}