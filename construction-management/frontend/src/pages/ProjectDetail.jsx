import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { projectsAPI, tasksAPI } from '../services/api';
import { ArrowLeft, Calendar, MapPin, DollarSign, FileText } from 'lucide-react';
import { format } from 'date-fns';
import GanttChart from '../components/gantt/GanttChart';

export default function ProjectDetail() {
  const { id } = useParams();
  const [project, setProject] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('gantt');

  useEffect(() => {
    fetchProjectData();
  }, [id]);

  const fetchProjectData = async () => {
    try {
      setLoading(true);
      const [projectRes, tasksRes] = await Promise.all([
        projectsAPI.getById(id),
        tasksAPI.getByProject(id),
      ]);
      setProject(projectRes.data);
      setTasks(tasksRes.data);
      setError('');
    } catch (err) {
      setError('プロジェクトデータの取得に失敗しました');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const getStatusLabel = (status) => {
    const labels = {
      PLANNING: '計画中',
      IN_PROGRESS: '進行中',
      COMPLETED: '完了',
      SUSPENDED: '中断',
    };
    return labels[status] || status;
  };

  const getStatusColor = (status) => {
    const colors = {
      PLANNING: 'bg-yellow-100 text-yellow-800',
      IN_PROGRESS: 'bg-blue-100 text-blue-800',
      COMPLETED: 'bg-green-100 text-green-800',
      SUSPENDED: 'bg-red-100 text-red-800',
    };
    return colors[status] || 'bg-gray-100 text-gray-800';
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('ja-JP', {
      style: 'currency',
      currency: 'JPY',
    }).format(amount);
  };

  if (loading) {
    return <div className="text-center py-8">読み込み中...</div>;
  }

  if (error || !project) {
    return (
      <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
        {error || 'プロジェクトが見つかりません'}
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="mb-6">
        <Link
          to="/projects"
          className="flex items-center space-x-2 text-blue-600 hover:text-blue-800 mb-4"
        >
          <ArrowLeft className="h-5 w-5" />
          <span>プロジェクト一覧に戻る</span>
        </Link>

        <div className="flex justify-between items-start">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 mb-2">
              {project.projectName}
            </h1>
            <span
              className={`inline-block px-3 py-1 rounded text-sm font-medium ${getStatusColor(
                project.status
              )}`}
            >
              {getStatusLabel(project.status)}
            </span>
          </div>
        </div>
      </div>

      {/* Project Info */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <h3 className="text-sm font-medium text-gray-500 mb-1">発注者</h3>
            <p className="text-lg text-gray-900">{project.client}</p>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-500 mb-1">工事場所</h3>
            <div className="flex items-center space-x-2">
              <MapPin className="h-5 w-5 text-gray-400" />
              <p className="text-lg text-gray-900">{project.location}</p>
            </div>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-500 mb-1">契約金額</h3>
            <div className="flex items-center space-x-2">
              <DollarSign className="h-5 w-5 text-gray-400" />
              <p className="text-lg text-gray-900">
                {formatCurrency(project.contractAmount)}
              </p>
            </div>
          </div>
          <div>
            <h3 className="text-sm font-medium text-gray-500 mb-1">工期</h3>
            <div className="flex items-center space-x-2">
              <Calendar className="h-5 w-5 text-gray-400" />
              <p className="text-lg text-gray-900">
                {format(new Date(project.startDate), 'yyyy年MM月dd日')} -{' '}
                {format(new Date(project.endDate), 'yyyy年MM月dd日')}
              </p>
            </div>
          </div>
        </div>

        {project.description && (
          <div className="mt-6">
            <h3 className="text-sm font-medium text-gray-500 mb-1">工事概要</h3>
            <p className="text-gray-900">{project.description}</p>
          </div>
        )}
      </div>

      {/* Tabs */}
      <div className="bg-white rounded-lg shadow">
        <div className="border-b border-gray-200">
          <nav className="flex space-x-8 px-6" aria-label="Tabs">
            <button
              onClick={() => setActiveTab('gantt')}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'gantt'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              工程表（ガントチャート）
            </button>
            <button
              onClick={() => setActiveTab('tasks')}
              className={`py-4 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'tasks'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}
            >
              タスク一覧
            </button>
            <Link
              to={`/projects/${id}/daily-reports`}
              className="py-4 px-1 border-b-2 border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 font-medium text-sm"
            >
              日報
            </Link>
          </nav>
        </div>

        <div className="p-6">
          {activeTab === 'gantt' && (
            <div>
              {tasks.length === 0 ? (
                <div className="text-center py-12">
                  <FileText className="h-12 w-12 text-gray-400 mx-auto mb-4" />
                  <p className="text-gray-500 mb-4">
                    タスクが登録されていません
                  </p>
                  <Link
                    to={`/projects/${id}/tasks/new`}
                    className="inline-block bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-md"
                  >
                    タスクを作成
                  </Link>
                </div>
              ) : (
                <GanttChart tasks={tasks} onTaskUpdate={fetchProjectData} />
              )}
            </div>
          )}

          {activeTab === 'tasks' && (
            <div>
              {tasks.length === 0 ? (
                <div className="text-center py-12">
                  <FileText className="h-12 w-12 text-gray-400 mx-auto mb-4" />
                  <p className="text-gray-500">タスクがありません</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {tasks.map((task) => (
                    <div
                      key={task.id}
                      className="border border-gray-200 rounded-lg p-4"
                    >
                      <div className="flex justify-between items-start mb-2">
                        <h4 className="font-semibold text-gray-900">
                          {task.taskName}
                        </h4>
                        <span className="text-sm text-gray-500">
                          進捗: {task.progressRate}%
                        </span>
                      </div>
                      <p className="text-sm text-gray-600 mb-2">
                        {task.description}
                      </p>
                      <div className="flex items-center space-x-4 text-sm text-gray-500">
                        <span>
                          {format(new Date(task.startDate), 'yyyy/MM/dd')} -{' '}
                          {format(new Date(task.endDate), 'yyyy/MM/dd')}
                        </span>
                        {task.isMilestone && (
                          <span className="bg-purple-100 text-purple-800 px-2 py-1 rounded text-xs">
                            マイルストーン
                          </span>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
