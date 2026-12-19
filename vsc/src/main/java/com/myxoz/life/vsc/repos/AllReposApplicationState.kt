package com.myxoz.life.vsc.repos

import androidx.lifecycle.ViewModel
import com.myxoz.life.storage.interfaces.CommitsInterface

class AllReposApplicationState(commitsInterface: CommitsInterface): ViewModel() {
    internal val allRepos = commitsInterface.getAllRepos
}