import { HeartPulse } from 'lucide-react'
import { Link, Outlet, Route, Routes } from 'react-router-dom'
import { PublicLayout } from '@/components/layout/PublicLayout'
import { AuthenticatedLayout } from '@/components/layout/AuthenticatedLayout'
import { ProtectedRoute } from './ProtectedRoute'
import { AuthErrorPage } from '@/pages/auth/AuthErrorPage'
import { LoginPage } from '@/pages/auth/LoginPage'
import { RegisterPage } from '@/pages/auth/RegisterPage'
import { SessionExpiredPage } from '@/pages/auth/SessionExpiredPage'
import { DashboardPage } from '@/pages/app/DashboardPage'
import { HealthPage } from '@/pages/HealthPage'
import { LandingPage } from '@/pages/LandingPage'
import { ProfilePage } from '@/pages/profile/ProfilePage'
import { CampaignPage } from '@/pages/campaigns/CampaignPage'
import { QuestionnairePage } from '@/pages/campaigns/QuestionnairePage'
import { InvitationPage } from '@/pages/invitations/InvitationPage'
import { InvitationsPage } from '@/pages/invitations/InvitationsPage'
import { TwinsPage } from '@/pages/twins/TwinsPage'
import { NotificationsPage } from '@/pages/notifications/NotificationsPage'
import { PartnerPairsPage } from '@/pages/partnerPairs/PartnerPairsPage'
import { PartnerPairDetailPage } from '@/pages/partnerPairs/PartnerPairDetailPage'
import { AdminRoute } from './AdminRoute'
import { AdminLayout } from '@/components/admin/AdminLayout'
import { AdminDashboardPage } from '@/pages/admin/AdminDashboardPage'
import { AdminCampaignFormPage } from '@/pages/admin/AdminCampaignFormPage'
import { AdminCampaignDetailPage } from '@/pages/admin/AdminCampaignDetailPage'
import { AdminQuestionFormPage } from '@/pages/admin/AdminQuestionFormPage'
import { AdminCampaignsPage } from '@/pages/admin/AdminCampaignsPage'
import { AdminQuestionsPage } from '@/pages/admin/AdminQuestionsPage'
import { AdminQuestionEditPage } from '@/pages/admin/AdminQuestionEditPage'

function NotFoundPage() {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center gap-4 text-center">
      <HeartPulse className="text-rose" size={36} />
      <h1 className="font-display text-3xl text-ink">Página no encontrada</h1>
      <Link className="text-rose-dark underline-offset-4 hover:underline" to="/health">
        Volver al estado del frontend
      </Link>
    </div>
  )
}

export function App() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<LandingPage />} />
        <Route path="/health" element={<HealthPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/signup" element={<RegisterPage />} />
        <Route path="/auth/error" element={<AuthErrorPage />} />
        <Route path="/auth/session-expired" element={<SessionExpiredPage />} />
        <Route path="/invite/:token" element={<InvitationPage />} />
        <Route path="/invite/:token/form" element={<QuestionnairePage invitationToken />} />
      </Route>
      <Route element={<ProtectedRoute />}>
        <Route
          path="/app"
          element={
            <AuthenticatedLayout>
              <DashboardPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/onboarding"
          element={
            <AuthenticatedLayout>
              <ProfilePage onboarding />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/profile"
          element={
            <AuthenticatedLayout>
              <ProfilePage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/campaign"
          element={
            <AuthenticatedLayout>
              <CampaignPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/campaign/:slug/form"
          element={
            <AuthenticatedLayout>
              <QuestionnairePage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/invitations"
          element={
            <AuthenticatedLayout>
              <InvitationsPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/twins"
          element={
            <AuthenticatedLayout>
              <TwinsPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/notifications"
          element={
            <AuthenticatedLayout>
              <NotificationsPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/partner-pairs"
          element={
            <AuthenticatedLayout>
              <PartnerPairsPage />
            </AuthenticatedLayout>
          }
        />
        <Route
          path="/app/partner-pairs/:pairId"
          element={
            <AuthenticatedLayout>
              <PartnerPairDetailPage />
            </AuthenticatedLayout>
          }
        />
      </Route>
      <Route element={<ProtectedRoute />}>
        <Route
          element={
            <AdminRoute>
              <AdminLayout>
                <Outlet />
              </AdminLayout>
            </AdminRoute>
          }
        >
          <Route path="/admin" element={<AdminDashboardPage />} />
          <Route path="/admin/campaigns" element={<AdminCampaignsPage />} />
          <Route path="/admin/campaigns/new" element={<AdminCampaignFormPage />} />
          <Route path="/admin/campaigns/:campaignId" element={<AdminCampaignDetailPage />} />
          <Route path="/admin/campaigns/:campaignId/edit" element={<AdminCampaignFormPage />} />
          <Route
            path="/admin/campaigns/:campaignId/questions/new"
            element={<AdminQuestionFormPage />}
          />
          <Route path="/admin/questions/new" element={<AdminQuestionFormPage />} />
          <Route path="/admin/questions" element={<AdminQuestionsPage />} />
          <Route path="/admin/questions/:questionId/edit" element={<AdminQuestionEditPage />} />
        </Route>
      </Route>
      <Route element={<PublicLayout />}>
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
