import { useCallback, useEffect, useMemo, useState } from "react";
import { api, clearAuth, jsonBody, readAuth, saveAuth } from "./api.js";

const blankJob = {
  title: "", description: "", requiredSkills: "", preferredSkills: "",
  experienceRequired: 0, location: "", salaryRange: "", status: "OPEN",
};

function App() {
  const [auth, setAuth] = useState(readAuth);
  const [tab, setTab] = useState("login");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [resumes, setResumes] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [analysis, setAnalysis] = useState(null);
  const [match, setMatch] = useState(null);
  const [search, setSearch] = useState("");
  const [candidateId, setCandidateId] = useState("");
  const [jobForm, setJobForm] = useState(blankJob);
  const [authForm, setAuthForm] = useState({
    firstName: "", lastName: "", email: "", password: "", role: "CANDIDATE",
  });
  const role = auth?.role;
  const isCandidate = role === "CANDIDATE";
  const canRecruit = role === "RECRUITER" || role === "ADMIN";

  const loadResumes = useCallback(async () => {
    const path = canRecruit
      ? `/api/v1/resumes/search?query=${encodeURIComponent(search)}`
      : "/api/v1/resumes";
    const result = await api(path);
    setResumes(result.content || []);
  }, [canRecruit, search]);

  const loadJobs = useCallback(async () => {
    const result = await api("/api/v1/jobs");
    setJobs(result.content || []);
  }, []);

  const loadData = useCallback(async () => {
    if (!auth) return;
    try {
      await Promise.all([loadResumes(), loadJobs()]);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, [auth, loadJobs, loadResumes]);

  useEffect(() => { loadData(); }, [loadData]);

  async function submitAuth(event) {
    event.preventDefault();
    setBusy(true); setError(""); setNotice("");
    try {
      const payload = tab === "login"
        ? { email: authForm.email, password: authForm.password }
        : authForm;
      const result = await api(`/api/v1/auth/${tab}`, { method: "POST", body: jsonBody(payload) });
      saveAuth(result); setAuth(result); setNotice(`Signed in as ${result.email}`);
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function uploadResume(event) {
    event.preventDefault();
    const file = event.currentTarget.elements.file.files[0];
    if (!file) return;
    setBusy(true); setError(""); setNotice("");
    try {
      const body = new FormData(); body.append("file", file);
      await api("/api/v1/resumes", { method: "POST", body });
      setNotice("Resume uploaded."); await loadResumes();
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function analyzeResume(id) {
    setBusy(true); setError(""); setMatch(null);
    try { setAnalysis(await api(`/api/v1/ai/resumes/${id}/analyze`)); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function apply(jobId) {
    setBusy(true); setError(""); setNotice("");
    try {
      await api(`/api/v1/applications/jobs/${jobId}`, { method: "POST" });
      setNotice("Application submitted.");
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function createJob(event) {
    event.preventDefault(); setBusy(true); setError(""); setNotice("");
    try {
      const { requiredSkills, preferredSkills, ...rest } = jobForm;
      await api("/api/v1/jobs", { method: "POST", body: jsonBody({
        ...rest, requiredskills: requiredSkills, preferredskills: preferredSkills,
      }) });
      setJobForm(blankJob); setNotice("Job created."); await loadJobs();
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function matchCandidate(jobId) {
    if (!candidateId.trim()) { setError("Enter a candidate ID."); return; }
    setBusy(true); setError(""); setAnalysis(null);
    try {
      setMatch(await api(`/api/v1/ai/jobs/${jobId}/candidates/${encodeURIComponent(candidateId)}/match`));
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  function signOut() {
    clearAuth(); setAuth(null); setResumes([]); setJobs([]); setAnalysis(null); setMatch(null);
    setNotice(""); setError("");
  }

  const initials = useMemo(() => (auth?.email || "U").slice(0, 1).toUpperCase(), [auth]);
  if (!auth) {
    return <main className="auth-page">
      <section className="auth-card">
        <div className="brand-mark">R</div>
        <p className="eyebrow">CAREER TOOLKIT</p>
        <h1>Make your next move count.</h1>
        <p className="muted">Sign in to analyze resumes and find stronger job matches.</p>
        <div className="tabs">
          <button className={tab === "login" ? "tab active" : "tab"} onClick={() => setTab("login")}>Log in</button>
          <button className={tab === "register" ? "tab active" : "tab"} onClick={() => setTab("register")}>Create account</button>
        </div>
        <form className="form-stack" onSubmit={submitAuth}>
          {tab === "register" && <>
            <label>First name<input required maxLength="100" value={authForm.firstName} onChange={field(setAuthForm, "firstName")} /></label>
            <label>Last name<input required maxLength="100" value={authForm.lastName} onChange={field(setAuthForm, "lastName")} /></label>
          </>}
          <label>Email address<input required type="email" value={authForm.email} onChange={field(setAuthForm, "email")} /></label>
          <label>Password<input required type="password" minLength="8" maxLength="120" value={authForm.password} onChange={field(setAuthForm, "password")} /></label>
          {tab === "register" && <label>Account type<select value={authForm.role} onChange={field(setAuthForm, "role")}>
            <option value="CANDIDATE">Candidate</option><option value="RECRUITER">Recruiter</option>
          </select></label>}
          <button className="button primary full" disabled={busy}>{busy ? "Please wait…" : tab === "login" ? "Log in" : "Create account"}</button>
        </form>
        <Messages error={error} notice={notice} />
      </section>
    </main>;
  }

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="sidebar-brand"><span className="brand-mark small">R</span><span>Resume<span className="brand-light">Analyzer</span></span></div>
      <div className="side-label">WORKSPACE</div>
      <div className="nav-item selected"><span>▦</span> Overview</div>
      <div className="sidebar-bottom">
        <div className="profile"><div className="avatar">{initials}</div><div className="profile-copy"><strong>{auth.email}</strong><span>{role?.toLowerCase()}</span></div></div>
        <button className="signout" onClick={signOut}>↗ <span>Sign out</span></button>
      </div>
    </aside>
    <main className="main-content">
      <header className="topbar"><div><p className="eyebrow">YOUR WORKSPACE</p><h1>{isCandidate ? "Candidate dashboard" : "Recruiter workspace"}</h1></div><div className="status-pill"><span /> {role}</div></header>
      <Messages error={error} notice={notice} />
      <section className="welcome-strip">
        <div><p className="eyebrow">WELCOME BACK</p><h2>{isCandidate ? "Build a profile that stands out." : "Find the right people, faster."}</h2><p>{isCandidate ? "Keep your resume ready and see how it aligns with open roles." : "Review candidate resumes and create opportunities for your team."}</p></div>
        <div className="welcome-icon">{isCandidate ? "✦" : "⌕"}</div>
      </section>

      <div className="section-heading"><div><p className="eyebrow">YOUR ACTIVITY</p><h2>{isCandidate ? "Resume & opportunities" : "Talent & opportunities"}</h2></div></div>
      <div className="workspace-grid">
        <section className="panel resume-panel">
          <PanelHeading icon="▤" title={isCandidate ? "Your resumes" : "Search resumes"} subtitle={isCandidate ? "Upload and analyze your latest resume." : "Find candidate resumes by their extracted text."} />
          {isCandidate ? <form className="upload-box" onSubmit={uploadResume}>
            <label className="file-picker">＋ <span>Choose a PDF or DOCX resume<input name="file" type="file" accept=".pdf,.docx" required /></span></label>
            <button className="button primary" disabled={busy}>Upload resume</button>
          </form> : <form className="inline-search" onSubmit={(e) => { e.preventDefault(); loadResumes(); }}>
            <input placeholder="Search resume text" value={search} onChange={(e) => setSearch(e.target.value)} />
            <button className="button secondary">Search</button>
          </form>}
          <div className="list-heading"><span>{resumes.length} {resumes.length === 1 ? "RESUME" : "RESUMES"}</span><button className="text-button" onClick={loadResumes}>Refresh ↻</button></div>
          <div className="data-list">{resumes.map((resume) => <div className="resume-row" key={resume.id}>
            <div className="file-icon">{resume.fileType === "PDF" ? "PDF" : "DOC"}</div>
            <div className="row-copy"><strong>{resume.fileName}</strong><span>Version {resume.versionNumber} · {resume.fileType}</span></div>
            <button className="button secondary compact" onClick={() => analyzeResume(resume.id)} disabled={busy}>Analyze</button>
          </div>)}{resumes.length === 0 && <Empty>No resumes found.</Empty>}</div>
        </section>

        <section className="panel jobs-panel">
          <PanelHeading icon="▣" title="Open opportunities" subtitle="Browse available roles and see potential matches." />
          {canRecruit && <form className="job-form" onSubmit={createJob}>
            <h3>Create a job</h3>
            <div className="two-fields">
              <input required placeholder="Job title" value={jobForm.title} onChange={field(setJobForm, "title")} />
              <input required placeholder="Location" value={jobForm.location} onChange={field(setJobForm, "location")} />
            </div>
            <textarea required placeholder="Job description" rows="3" value={jobForm.description} onChange={field(setJobForm, "description")} />
            <div className="two-fields">
              <input required placeholder="Required skills (comma separated)" value={jobForm.requiredSkills} onChange={field(setJobForm, "requiredSkills")} />
              <input type="number" min="0" placeholder="Years of experience" value={jobForm.experienceRequired} onChange={(e) => setJobForm({ ...jobForm, experienceRequired: Number(e.target.value) })} />
            </div>
            <button className="button primary" disabled={busy}>Create job</button>
          </form>}
          <div className="data-list job-list">{jobs.map((job) => <div className="job-card" key={job.id}>
            <div className="job-title-row"><div><strong>{job.title}</strong><span>{job.location} · {job.experienceRequired} years experience</span></div><span className={`tag ${job.status?.toLowerCase()}`}>{job.status}</span></div>
            <p>{job.description}</p><div className="skill-tags">{job.requiredskills.split(/[,;|]/).map(s => s.trim()).filter(Boolean).slice(0, 5).map(skill => <span key={skill}>{skill}</span>)}</div>
            <div className="job-actions">
              {isCandidate && <button className="button primary compact" onClick={() => apply(job.id)} disabled={busy}>Apply</button>}
              {canRecruit && <><input aria-label="Candidate ID" placeholder="Candidate ID" value={candidateId} onChange={(e) => setCandidateId(e.target.value)} /><button className="button secondary compact" onClick={() => matchCandidate(job.id)} disabled={busy}>Match</button></>}
            </div>
          </div>)}{jobs.length === 0 && <Empty>No jobs found.</Empty>}</div>
        </section>
      </div>
      {analysis && <AnalysisPanel analysis={analysis} onClose={() => setAnalysis(null)} />}
      {match && <MatchPanel match={match} onClose={() => setMatch(null)} />}
    </main>
  </div>;
}

function field(setter, name) {
  return (event) => setter((previous) => ({ ...previous, [name]: event.target.value }));
}
function Messages({ error, notice }) {
  return <>{error && <div className="message error">{error}</div>}{notice && <div className="message success">{notice}</div>}</>;
}
function PanelHeading({ icon, title, subtitle }) {
  return <div className="panel-heading"><div className="panel-icon">{icon}</div><div><h3>{title}</h3><p>{subtitle}</p></div></div>;
}
function Empty({ children }) { return <div className="empty-state">{children}</div>; }
function AnalysisPanel({ analysis, onClose }) {
  return <section className="result-panel">
    <div className="result-title"><div><p className="eyebrow">RESUME ANALYSIS</p><h2>Analysis results</h2></div><button className="icon-button" onClick={onClose}>×</button></div>
    <div className="score-box"><strong>{analysis.score}<small>/100</small></strong><span>Resume score</span></div>
    <ResultList title="Technical skills" items={analysis.technicalskills} />
    <ResultList title="Soft skills" items={analysis.softskills} />
    <ResultList title="Strengths" items={analysis.strengths} />
    <ResultList title="Skill gaps" items={analysis.skillGaps} />
    <ResultList title="Suggestions" items={analysis.suggestions} />
    <p><strong>Experience</strong><br />{analysis.experienceSummary || "No experience summary identified."}</p>
    <p><strong>Education</strong><br />{analysis.educationSummary || "No education summary identified."}</p>
  </section>;
}
function MatchPanel({ match, onClose }) {
  return <section className="result-panel">
    <div className="result-title"><div><p className="eyebrow">JOB MATCH</p><h2>Candidate fit</h2></div><button className="icon-button" onClick={onClose}>×</button></div>
    <div className="score-box"><strong>{match.matchPercentage}<small>%</small></strong><span>Match score</span></div>
    <ResultList title="Matched skills" items={match.matchedskills} />
    <ResultList title="Missing skills" items={match.missingskills} />
    <ResultList title="Recommendations" items={match.recommendations} />
  </section>;
}
function ResultList({ title, items = [] }) {
  return <div className="result-list"><h3>{title}</h3>{items.length ? <div className="skill-tags">{items.map((item) => <span key={item}>{item}</span>)}</div> : <p className="muted">None identified.</p>}</div>;
}

export default App;
