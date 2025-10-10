-- WebRTC StudioSync Demo Database Schema & Data
-- Compatible with PWB (Producer Workbench) platform
-- For demo purposes with simplified authentication

-- Drop existing tables if they exist (be careful in production!)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS session_messages;
DROP TABLE IF EXISTS file_comments;
DROP TABLE IF EXISTS session_participants;
DROP TABLE IF EXISTS live_sessions;
DROP TABLE IF EXISTS project_files;
DROP TABLE IF EXISTS project_members;
DROP TABLE IF EXISTS projects;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS sessions;
DROP TABLE IF EXISTS participants;
DROP TABLE IF EXISTS tracks;
SET FOREIGN_KEY_CHECKS = 1;

-- Create Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) UNIQUE NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255), -- Nullable for demo quick login
    full_name VARCHAR(100) NOT NULL,
    role ENUM('PRODUCER', 'CUSTOMER', 'ADMIN') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
    balance DECIMAL(15,2) DEFAULT 0.00,
    
    -- Demo flags
    is_demo_account BOOLEAN DEFAULT FALSE,
    demo_login_token VARCHAR(100),
    avatar_url VARCHAR(500),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_demo_login (is_demo_account, demo_login_token),
    INDEX idx_role_status (role, status)
);

-- Create Projects table
CREATE TABLE projects (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    creator_id BIGINT NOT NULL,
    client_id BIGINT,
    status ENUM('PENDING', 'IN_PROGRESS', 'REVISION', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    
    -- Music metadata
    genre VARCHAR(50),
    bpm INT,
    key_signature VARCHAR(10),
    estimated_duration_days INT DEFAULT 30,
    
    -- Demo specific
    is_demo_project BOOLEAN DEFAULT FALSE,
    demo_scenario VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (creator_id) REFERENCES users(id),
    FOREIGN KEY (client_id) REFERENCES users(id),
    
    INDEX idx_demo_scenario (is_demo_project, demo_scenario),
    INDEX idx_creator_status (creator_id, status)
);

-- Create Project Members table
CREATE TABLE project_members (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    project_role ENUM('OWNER', 'CLIENT', 'COLLABORATOR') NOT NULL,
    revenue_share_percentage DECIMAL(5,2) DEFAULT 0.00,
    
    -- Live session permissions
    can_host_sessions BOOLEAN DEFAULT FALSE,
    can_upload_files BOOLEAN DEFAULT TRUE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    
    UNIQUE KEY unique_project_member (project_id, user_id)
);

-- Create Project Files table
CREATE TABLE project_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    milestone_id BIGINT NULL,
    
    -- File info
    original_filename VARCHAR(255) NOT NULL,
    stored_filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100),
    
    -- Audio metadata
    duration_seconds DECIMAL(8,2),
    sample_rate INT,
    bit_rate INT,
    
    -- Versioning
    version INT DEFAULT 1,
    is_latest_version BOOLEAN DEFAULT TRUE,
    parent_file_id BIGINT,
    
    -- Approval workflow
    approval_status ENUM('PENDING', 'APPROVED', 'REJECTED', 'REVISION_NEEDED') DEFAULT 'PENDING',
    approved_by BIGINT,
    approved_at TIMESTAMP,
    
    -- Demo categorization
    file_category ENUM('INSTRUMENTAL', 'VOCAL', 'MIX', 'REFERENCE', 'DEMO') NOT NULL,
    
    uploaded_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_file_id) REFERENCES project_files(id),
    FOREIGN KEY (uploaded_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    
    INDEX idx_project_category (project_id, file_category),
    INDEX idx_version_latest (version, is_latest_version)
);

-- Create File Comments table
CREATE TABLE file_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    comment_text TEXT NOT NULL,
    timestamp_seconds DECIMAL(8,2),
    
    -- Thread support
    parent_comment_id BIGINT,
    
    -- Live session context
    session_id VARCHAR(100),
    
    comment_type ENUM('FEEDBACK', 'SUGGESTION', 'APPROVAL', 'ISSUE', 'QUESTION', 'NOTE') DEFAULT 'FEEDBACK',
    
    -- Resolution tracking
    is_resolved BOOLEAN DEFAULT FALSE,
    resolved_by BIGINT,
    resolved_at TIMESTAMP,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (file_id) REFERENCES project_files(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parent_comment_id) REFERENCES file_comments(id),
    FOREIGN KEY (resolved_by) REFERENCES users(id),
    
    INDEX idx_file_timeline (file_id, timestamp_seconds),
    INDEX idx_session_comments (session_id, created_at)
);

-- Create Live Sessions table
CREATE TABLE live_sessions (
    id VARCHAR(100) PRIMARY KEY,
    project_id BIGINT NOT NULL,
    host_id BIGINT NOT NULL,
    session_title VARCHAR(200) NOT NULL,
    session_description TEXT,
    
    session_type ENUM('PROJECT_KICKOFF', 'MILESTONE_REVIEW', 'FEEDBACK_SESSION', 'REVISION_PLANNING', 'FINAL_APPROVAL') NOT NULL,
    
    -- Agora integration
    agora_channel_name VARCHAR(100) NOT NULL UNIQUE,
    agora_app_id VARCHAR(100) NOT NULL,
    agora_token_expires_at TIMESTAMP,
    
    -- Session management
    status ENUM('SCHEDULED', 'ACTIVE', 'PAUSED', 'ENDED', 'CANCELLED') DEFAULT 'SCHEDULED',
    max_participants INT DEFAULT 6,
    current_participants INT DEFAULT 0,
    
    -- Timing
    scheduled_start TIMESTAMP,
    actual_start TIMESTAMP,
    ended_at TIMESTAMP,
    
    -- Demo features
    demo_scenario VARCHAR(100),
    pre_loaded_files JSON,
    
    -- Recording
    recording_enabled BOOLEAN DEFAULT FALSE,
    recording_url VARCHAR(500),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (host_id) REFERENCES users(id),
    
    INDEX idx_project_type (project_id, session_type),
    INDEX idx_status_scheduled (status, scheduled_start),
    INDEX idx_demo_scenario (demo_scenario)
);

-- Create Session Participants table
CREATE TABLE session_participants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL,
    user_id BIGINT NOT NULL,
    
    participant_role ENUM('HOST', 'CLIENT', 'COLLABORATOR', 'OBSERVER') NOT NULL,
    
    -- Permissions
    can_share_audio BOOLEAN DEFAULT TRUE,
    can_share_video BOOLEAN DEFAULT TRUE,
    can_share_screen BOOLEAN DEFAULT FALSE,
    can_upload_files BOOLEAN DEFAULT FALSE,
    can_control_playback BOOLEAN DEFAULT FALSE,
    can_approve_files BOOLEAN DEFAULT FALSE,
    
    -- Session tracking
    invitation_status ENUM('INVITED', 'ACCEPTED', 'DECLINED', 'REMOVED') DEFAULT 'INVITED',
    joined_at TIMESTAMP,
    left_at TIMESTAMP,
    total_session_time BIGINT DEFAULT 0,
    
    -- Agora specific
    agora_uid INT UNSIGNED,
    agora_token VARCHAR(500),
    agora_token_expires_at TIMESTAMP,
    
    -- Real-time status
    is_online BOOLEAN DEFAULT FALSE,
    audio_enabled BOOLEAN DEFAULT TRUE,
    video_enabled BOOLEAN DEFAULT TRUE,
    screen_sharing BOOLEAN DEFAULT FALSE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (session_id) REFERENCES live_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    
    UNIQUE KEY unique_session_user (session_id, user_id),
    INDEX idx_role_status (participant_role, invitation_status)
);

-- Create Session Messages table
CREATE TABLE session_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL,
    sender_id BIGINT,
    
    message_text TEXT NOT NULL,
    message_type ENUM('TEXT', 'SYSTEM', 'FILE_SHARE', 'TIMESTAMP_LINK', 'ACTION_NOTIFICATION') DEFAULT 'TEXT',
    
    metadata JSON,
    reply_to_message_id BIGINT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (session_id) REFERENCES live_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (reply_to_message_id) REFERENCES session_messages(id),
    
    INDEX idx_session_time (session_id, created_at)
);

-- Insert Demo Users
INSERT INTO users (email, username, password_hash, full_name, role, is_demo_account, demo_login_token, avatar_url) VALUES
('alex@studiosync.demo', 'alex_producer', NULL, 'Alex Martinez', 'PRODUCER', TRUE, 'PRODUCER_DEMO_001', '/avatars/alex.jpg'),
('sarah@studiosync.demo', 'sarah_client', NULL, 'Sarah Johnson', 'CUSTOMER', TRUE, 'CLIENT_DEMO_001', '/avatars/sarah.jpg'),
('mike@studiosync.demo', 'mike_producer', NULL, 'Mike Chen', 'PRODUCER', TRUE, 'PRODUCER_DEMO_002', '/avatars/mike.jpg'),
('emma@studiosync.demo', 'emma_client', NULL, 'Emma Davis', 'CUSTOMER', TRUE, 'CLIENT_DEMO_002', '/avatars/emma.jpg'),
('admin@studiosync.demo', 'admin_demo', NULL, 'Demo Admin', 'ADMIN', TRUE, 'ADMIN_DEMO_001', '/avatars/admin.jpg'),
('david@studiosync.demo', 'david_collab', NULL, 'David Wilson', 'PRODUCER', TRUE, 'COLLAB_DEMO_001', '/avatars/david.jpg');

-- Insert Demo Projects
INSERT INTO projects (title, description, creator_id, client_id, status, genre, bpm, key_signature, is_demo_project, demo_scenario) VALUES
('Summer Vibes 2024', 'Upbeat pop anthem for summer release. Client wants energetic, catchy melodies with modern production.', 1, 2, 'IN_PROGRESS', 'Pop', 128, 'C Major', TRUE, 'POP_COLLABORATION'),
('Midnight Study Beats', 'Lo-Fi instrumental collection for streaming platforms. Focus on relaxing, atmospheric sounds.', 3, 4, 'REVISION', 'Lo-Fi', 85, 'A Minor', TRUE, 'LOFI_REVIEW'),
('TechStart Brand Music', 'Corporate jingle and background music for tech startup. Professional, innovative sound.', 1, 4, 'COMPLETED', 'Commercial', 120, 'G Major', TRUE, 'COMMERCIAL_FINAL'),
('Indie Rock EP', 'Alternative rock EP with 4 tracks. Raw, authentic sound with emotional depth.', 3, 2, 'IN_PROGRESS', 'Rock', 140, 'E Minor', TRUE, 'ROCK_COLLABORATION');

-- Insert Project Members (collaborators)
INSERT INTO project_members (project_id, user_id, project_role, can_host_sessions, can_upload_files) VALUES
(1, 1, 'OWNER', TRUE, TRUE),    -- Alex owns Summer Vibes
(1, 2, 'CLIENT', FALSE, TRUE),  -- Sarah is client
(1, 6, 'COLLABORATOR', TRUE, TRUE), -- David collaborates

(2, 3, 'OWNER', TRUE, TRUE),    -- Mike owns Lo-Fi
(2, 4, 'CLIENT', FALSE, TRUE),  -- Emma is client

(3, 1, 'OWNER', TRUE, TRUE),    -- Alex owns TechStart
(3, 4, 'CLIENT', FALSE, TRUE),  -- Emma is client

(4, 3, 'OWNER', TRUE, TRUE),    -- Mike owns Indie Rock
(4, 2, 'CLIENT', FALSE, TRUE);  -- Sarah is client

-- Insert Demo Audio Files
INSERT INTO project_files (project_id, original_filename, stored_filename, file_path, file_size, duration_seconds, mime_type, file_category, uploaded_by, approval_status) VALUES
-- Summer Vibes 2024 files
(1, 'Summer_Anthem_Instrumental_v1.mp3', 'demo_001_instrumental.mp3', '/uploads/demo/demo_001_instrumental.mp3', 4567890, 180.5, 'audio/mpeg', 'INSTRUMENTAL', 1, 'PENDING'),
(1, 'Summer_Anthem_Vocal_Demo.mp3', 'demo_001_vocal.mp3', '/uploads/demo/demo_001_vocal.mp3', 3234567, 175.2, 'audio/mpeg', 'VOCAL', 2, 'APPROVED'),
(1, 'Reference_Track_Similar_Vibe.mp3', 'demo_001_reference.mp3', '/uploads/demo/demo_001_reference.mp3', 5678901, 195.8, 'audio/mpeg', 'REFERENCE', 1, 'APPROVED'),

-- Lo-Fi Beat files
(2, 'Midnight_Study_Beat_v2.mp3', 'demo_002_lofi.mp3', '/uploads/demo/demo_002_lofi.mp3', 6789012, 240.0, 'audio/mpeg', 'INSTRUMENTAL', 3, 'REVISION_NEEDED'),
(2, 'Lofi_With_Vinyl_Effects.mp3', 'demo_002_vinyl.mp3', '/uploads/demo/demo_002_vinyl.mp3', 6543210, 240.0, 'audio/mpeg', 'MIX', 3, 'PENDING'),

-- TechStart files
(3, 'Corporate_Jingle_30sec.mp3', 'demo_003_jingle.mp3', '/uploads/demo/demo_003_jingle.mp3', 1234567, 30.0, 'audio/mpeg', 'MIX', 1, 'APPROVED'),
(3, 'Background_Music_Loop.mp3', 'demo_003_background.mp3', '/uploads/demo/demo_003_background.mp3', 2345678, 120.0, 'audio/mpeg', 'INSTRUMENTAL', 1, 'APPROVED'),

-- Indie Rock EP files
(4, 'Track01_Rough_Mix.mp3', 'demo_004_track01.mp3', '/uploads/demo/demo_004_track01.mp3', 7890123, 210.3, 'audio/mpeg', 'MIX', 3, 'PENDING'),
(4, 'Guitar_Overdubs_Only.mp3', 'demo_004_guitar.mp3', '/uploads/demo/demo_004_guitar.mp3', 3456789, 205.7, 'audio/mpeg', 'INSTRUMENTAL', 3, 'PENDING'),

-- Demo Live Session Track (for synchronized playback testing)
(1, 'Live_Session_Demo_Track.mp3', '1a3a6e26-6bc4-4be9-bf44-598800955055.mp3', '/uploads/tracks/1a3a6e26-6bc4-4be9-bf44-598800955055.mp3', 3500000, 210.0, 'audio/mpeg', 'MIX', 1, 'APPROVED');

-- Insert Sample Timeline Comments
INSERT INTO file_comments (file_id, user_id, comment_text, timestamp_seconds, comment_type) VALUES
(1, 2, 'Love the energy in this drop! Maybe add some reverb tail?', 45.5, 'FEEDBACK'),
(1, 2, 'The bridge at 2:00 feels a bit empty. Could use harmony vocals.', 120.0, 'SUGGESTION'),
(1, 6, 'Nice work on the production! The kick hits perfectly.', NULL, 'APPROVAL'),
(2, 1, 'Vocal timing is slightly off on this word. Easy fix though.', 30.2, 'ISSUE'),
(4, 4, 'Perfect vibe for lo-fi! This is exactly what we discussed.', 60.0, 'APPROVAL'),
(4, 4, 'The vinyl crackle might be too prominent here.', 180.5, 'FEEDBACK'),
(6, 4, 'This jingle is spot on! Approved for final use.', NULL, 'APPROVAL'),
(8, 2, 'Guitar tone is amazing! Can we get the bass a bit more prominent?', 85.3, 'SUGGESTION');

-- Insert Demo Live Sessions
INSERT INTO live_sessions (id, project_id, host_id, session_title, session_description, session_type, agora_channel_name, agora_app_id, status, demo_scenario, pre_loaded_files, scheduled_start) VALUES
('DEMO_SESSION_001', 1, 1, 'Summer Vibes Review Session', 'Review latest instrumental and vocal tracks, discuss mix feedback', 'FEEDBACK_SESSION', 'studiosync_demo_001', 'demo_agora_app_id', 'SCHEDULED', 'POP_COLLABORATION_REVIEW', '[1,2,3]', DATE_ADD(NOW(), INTERVAL 10 MINUTE)),
('DEMO_SESSION_002', 2, 3, 'Lo-Fi Beat Revision Planning', 'Plan revisions based on client feedback for midnight study beats', 'REVISION_PLANNING', 'studiosync_demo_002', 'demo_agora_app_id', 'ENDED', 'LOFI_REVISION_COMPLETE', '[4,5]', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
('DEMO_SESSION_003', 4, 3, 'Indie Rock Pre-Production', 'Initial project kickoff and creative direction discussion', 'PROJECT_KICKOFF', 'studiosync_demo_003', 'demo_agora_app_id', 'ACTIVE', 'ROCK_KICKOFF_ACTIVE', '[8,9]', DATE_SUB(NOW(), INTERVAL 30 MINUTE));

-- Insert Session Participants
INSERT INTO session_participants (session_id, user_id, participant_role, invitation_status, can_control_playback, can_approve_files, can_share_screen) VALUES
-- Session 1 participants
('DEMO_SESSION_001', 1, 'HOST', 'ACCEPTED', TRUE, FALSE, TRUE),
('DEMO_SESSION_001', 2, 'CLIENT', 'ACCEPTED', FALSE, TRUE, FALSE),
('DEMO_SESSION_001', 6, 'COLLABORATOR', 'INVITED', FALSE, FALSE, TRUE),

-- Session 2 participants (ended)
('DEMO_SESSION_002', 3, 'HOST', 'ACCEPTED', TRUE, FALSE, TRUE),
('DEMO_SESSION_002', 4, 'CLIENT', 'ACCEPTED', FALSE, TRUE, FALSE),

-- Session 3 participants (active)
('DEMO_SESSION_003', 3, 'HOST', 'ACCEPTED', TRUE, FALSE, TRUE),
('DEMO_SESSION_003', 2, 'CLIENT', 'ACCEPTED', FALSE, TRUE, FALSE);

-- Insert Sample Session Messages
INSERT INTO session_messages (session_id, sender_id, message_text, message_type) VALUES
('DEMO_SESSION_002', NULL, 'Session started by Mike Chen', 'SYSTEM'),
('DEMO_SESSION_002', 4, 'Hi Mike! Ready to discuss the revisions', 'TEXT'),
('DEMO_SESSION_002', 3, 'Perfect! I\'ve loaded the latest mix. Let me know what you think', 'TEXT'),
('DEMO_SESSION_002', NULL, 'File shared: Lofi_With_Vinyl_Effects.mp3', 'FILE_SHARE'),
('DEMO_SESSION_002', 4, 'The vinyl effect is too strong at 3:00. Can we tone it down?', 'TEXT'),
('DEMO_SESSION_002', 3, 'Absolutely! I\'ll adjust that in the next version', 'TEXT'),
('DEMO_SESSION_002', NULL, 'Session ended', 'SYSTEM'),

('DEMO_SESSION_003', NULL, 'Session started by Mike Chen', 'SYSTEM'),
('DEMO_SESSION_003', 2, 'Excited to start this project! Love the indie rock direction', 'TEXT'),
('DEMO_SESSION_003', 3, 'Thanks Sarah! I think this will be our best work yet', 'TEXT');

-- Update some participants as online for active session
UPDATE session_participants SET 
    is_online = TRUE, 
    joined_at = DATE_SUB(NOW(), INTERVAL 25 MINUTE),
    agora_uid = FLOOR(RAND() * 1000000) + 100000
WHERE session_id = 'DEMO_SESSION_003';

-- Update session participant counts
UPDATE live_sessions SET current_participants = (
    SELECT COUNT(*) FROM session_participants 
    WHERE session_participants.session_id = live_sessions.id 
    AND invitation_status = 'ACCEPTED'
);

-- Set some session timestamps for ended session
UPDATE live_sessions SET 
    actual_start = DATE_SUB(NOW(), INTERVAL 3 HOUR),
    ended_at = DATE_SUB(NOW(), INTERVAL 2 HOUR)
WHERE id = 'DEMO_SESSION_002';

-- Set active session start time
UPDATE live_sessions SET 
    actual_start = DATE_SUB(NOW(), INTERVAL 30 MINUTE)
WHERE id = 'DEMO_SESSION_003';

COMMIT;