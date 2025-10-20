package com.clu.idea.utils;

import com.clu.idea.MyPluginException;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProcessCanceledException;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiClassType;
import com.intellij.psi.PsiType;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;

import static com.clu.idea.utils.MyPojoToJsonCore.GSON;

/**
 * POJO转JSON的操作类
 * 该类继承自AnAction，用于在IntelliJ IDEA中将选中的POJO类转换为JSON格式并复制到剪贴板
 */
public class MyPojoToJsonAction extends AnAction {

    /**
     * 获取动作更新线程类型
     * @return ActionUpdateThread.BGT 后台线程
     */
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        // BGT (Background Thread) 用于不需要UI访问的update操作
        // 因为我们的update()方法只是检查PSI类型,不需要EDT
        return ActionUpdateThread.BGT;
    }

    /**
     * 更新动作状态，在界面显示前调用
     * @param e 动作事件上下文
     */
    @Override
    public void update(AnActionEvent e) {
        DataContext dataContext = e.getDataContext();
        PsiType psiType = MyPojoToJsonCore.checkAndGetPsiType(dataContext);
        boolean enabled = psiType != null;
        System.out.println("[MyPojoToJson] update() - PsiType: " + psiType + ", enabled: " + enabled);
        e.getPresentation().setEnabled(enabled);
    }

    /**
     * 执行动作的主要逻辑
     * @param e 动作事件上下文
     */
    @Override
    public void actionPerformed(AnActionEvent e) {
        System.out.println("[MyPojoToJson] actionPerformed() called!");
        Project project = e.getProject();
        if (project == null) {
            System.out.println("[MyPojoToJson] Project is null, returning");
            return;
        }

        DataContext dataContext = e.getDataContext();

        PsiClassType psiType = MyPojoToJsonCore.checkAndGetPsiType(dataContext);
        if (psiType == null) {
            System.out.println("[MyPojoToJson] PsiType is null, returning");
            return;
        }

        String className = MyPojoToJsonCore.getClassName(psiType);
        System.out.println("[MyPojoToJson] Converting class: " + className);

        // 在后台任务中执行转换过程
        ProgressManager.getInstance().run(new Task.Backgroundable(project, "Converting " + className + " to JSON...") {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                // 设置进度条初始状态
                indicator.setFraction(0.1);
                indicator.setText("90% to finish");
                ProcessingInfo processingInfo = new ProcessingInfo().setProject(project).setProgressIndicator(indicator);
                try {
                    // 在读取操作中解析POJO类型
                    ApplicationManager.getApplication().runReadAction(() -> {
                        Object result = MyPojoToJsonCore.resolveType(psiType, processingInfo);
                        // fix simpleType not support
                        processingInfo.setResultIfAbsent(result);
                    });
                } catch (ProcessCanceledException e) {
                    // ignore
                } finally {
                    // 完成进度条
                    indicator.setFraction(1.0);
                    indicator.setText("finished");
                    indicator.cancel();
                }

                Object result = processingInfo.getResult();
                if (result == null) {
                    return;
                }

                // 将结果转换为JSON字符串
                String json = GSON.toJson(result);
                try {
                    json = MyPojoToJsonCore.myFormat(json);
                } catch (IOException ex) {
                    throw new MyPluginException("Error", ex);
                }
                
                // 将JSON复制到系统剪贴板
                StringSelection selection = new StringSelection(json);
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                clipboard.setContents(selection, selection);

                // 显示成功通知
                String message = "Convert " + className + " to JSON success, copied to clipboard.";
                Notification success = NotificationGroupManager.getInstance()
                        .getNotificationGroup("myPojoToJson.NotificationGroup")
                        .createNotification(message, NotificationType.INFORMATION);
                Notifications.Bus.notify(success, project);
            }
        });

//        try {
//
//        } catch (MyPluginException exception) {
//            Notifications.Bus.notify(notifyGroup.createNotification(exception.getMessage(), NotificationType.WARNING), project);
//        } catch (Exception var14) {
//            Notifications.Bus.notify(notifyGroup.createNotification("Convert to JSON failed.", NotificationType.ERROR), project);
//        }
    }

}