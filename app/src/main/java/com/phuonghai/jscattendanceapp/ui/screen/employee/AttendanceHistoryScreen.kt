package com.phuonghai.jscattendanceapp.ui.screen.employee

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state = viewModel.uiState

    ReportCard(user = state.user)
}

@Composable
fun ReportCard(
    user: User?
)
{
    if (user == null)
    {
        Text("No user data")
        return
    }
    Text(text = user.name)
}