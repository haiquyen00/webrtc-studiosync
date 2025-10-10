import { useState } from 'react';
import { useSessionStore } from './store/sessionStore';
import DemoLoginPage from './components/DemoLoginPage';
import ProjectDashboard from './components/ProjectDashboard';
import LiveSessionRoom from './components/LiveSessionRoom';
import './index.css';
import './App.css';

function App() {
  const { currentUser, setCurrentUser, selectedProject, setSelectedProject, logout } = useSessionStore();
  const [currentView, setCurrentView] = useState<'login' | 'dashboard' | 'session'>('login');
  const [activeSessionId, setActiveSessionId] = useState<string | null>(null);

  const handleLoginSuccess = (user: any) => {
    setCurrentUser(user);
    setCurrentView('dashboard');
  };

  const handleLogout = () => {
    logout();
    setCurrentView('login');
    setActiveSessionId(null);
  };

  const handleJoinSession = (sessionId: string, project: any) => {
    setSelectedProject(project);
    setActiveSessionId(sessionId);
    setCurrentView('session');
  };

  const handleLeaveSession = () => {
    setActiveSessionId(null);
    setCurrentView('dashboard');
  };

  return (
    <div className="App">
      {currentView === 'login' && (
        <DemoLoginPage onLoginSuccess={handleLoginSuccess} />
      )}

      {currentView === 'dashboard' && currentUser && (
        <ProjectDashboard
          currentUser={currentUser}
          onLogout={handleLogout}
          onJoinSession={handleJoinSession}
        />
      )}

      {currentView === 'session' && activeSessionId && selectedProject && currentUser && (
        <LiveSessionRoom
          sessionId={activeSessionId}
          project={selectedProject}
          onLeave={handleLeaveSession}
        />
      )}
    </div>
  );
}

export default App;
