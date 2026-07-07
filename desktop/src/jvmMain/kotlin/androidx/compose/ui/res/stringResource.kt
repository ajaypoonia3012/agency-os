package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import com.example.agencyos.R
import com.example.agencyos.desktop.DesktopStringProvider

@Composable
fun stringResource(id: Int): String {
    val isHindi = DesktopStringProvider.isHindi
    return when (id) {
        R.string.app_name -> if (isHindi) "एजेंसीओएस" else "AgencyOS"
        R.string.nav_dashboard -> if (isHindi) "डैशबोर्ड" else "Dashboard"
        R.string.nav_workspaces -> if (isHindi) "कार्यक्षेत्र" else "Workspaces"
        R.string.nav_financials -> if (isHindi) "वित्तीय" else "Financials"
        R.string.nav_search -> if (isHindi) "वैश्विक खोज" else "Global Search"
        R.string.nav_settings -> if (isHindi) "सेटिंग्स" else "Settings"
        R.string.db_no_alerts -> if (isHindi) "कोई सक्रिय सूचना नहीं।" else "No active notifications."
        R.string.permission_denied -> if (isHindi) "अनुमति अस्वीकृत। आपकी भूमिका में इस सुविधा तक पहुंच नहीं है।" else "Permission Denied. Your role does not have access to this feature."
        else -> ""
    }
}
