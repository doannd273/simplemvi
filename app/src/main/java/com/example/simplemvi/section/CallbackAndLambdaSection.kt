package com.example.simplemvi.section

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/**
 * Section này giải thích callback và lambda trong Android/Kotlin.
 *
 * Ý chính:
 * - Callback là một pattern: truyền một hành động vào để hệ thống gọi lại sau.
 * - Lambda là một cú pháp/kiểu dữ liệu: một function ngắn có thể truyền như value.
 * - Lambda thường được dùng để viết callback gọn hơn.
 *
 * Nói thẳng cho khỏi nhầm: callback và lambda không phải hai thứ đối lập.
 * Callback là "vai trò", lambda là "cách viết".
 */
class CallbackAndLambdaSection {

    /**
     * Data mẫu để dùng trong các ví dụ bên dưới.
     *
     * Trong app thật, đây thường là User domain model hoặc UI model.
     */
    data class UserUiModel(
        val id: String,
        val name: String,
    )

    /**
     * CASE 1: Callback bằng interface.
     *
     * Đây là kiểu callback truyền thống trong Android/Java.
     * Object nào muốn nhận kết quả thì implement interface này.
     *
     * Dùng tốt khi:
     * - Callback có nhiều event: success, error, loading, retry...
     * - API public cần contract rõ ràng, đọc tên method là hiểu ý nghĩa.
     * - Codebase Java/Kotlin mixed, cần Java gọi được dễ.
     *
     * Nhược điểm:
     * - Verbose hơn lambda.
     * - Dễ tạo nhiều interface nhỏ nếu thiết kế thiếu kỷ luật.
     */
    interface LoadUserCallback {
        fun onSuccess(user: UserUiModel)
        fun onError(error: Throwable)
    }

    /**
     * Ví dụ dùng callback interface.
     *
     * Hàm này không return User trực tiếp vì giả lập kiểu "làm xong gọi lại".
     * Trong Android thực tế, pattern này gặp ở listener, old async API, SDK callback.
     */
    fun loadUserWithCallback(userId: String, callback: LoadUserCallback) {
        if (userId.isBlank()) {
            callback.onError(IllegalArgumentException("userId must not be blank"))
            return
        }

        val user = UserUiModel(
            id = userId,
            name = "User $userId",
        )
        callback.onSuccess(user)
    }

    /**
     * CASE 2: Callback bằng lambda.
     *
     * Lambda ở đây là `(UserUiModel) -> Unit`.
     * Nghĩa là: nhận một UserUiModel, không trả về gì.
     *
     * Dùng tốt khi:
     * - Chỉ có một hành động chính, ví dụ click item, chọn user, submit form.
     * - Muốn caller truyền logic ngắn gọn.
     * - Code thuần Kotlin, ưu tiên readability và ít boilerplate.
     *
     * Nhược điểm:
     * - Nếu có quá nhiều lambda parameter, call-site sẽ khó đọc.
     * - Nếu lambda bị giữ quá lâu bởi object sống lâu, có thể vô tình giữ reference Activity/Fragment.
     */
    fun loadUserWithLambda(
        userId: String,
        onSuccess: (UserUiModel) -> Unit,
        onError: (Throwable) -> Unit = {},
    ) {
        if (userId.isBlank()) {
            onError(IllegalArgumentException("userId must not be blank"))
            return
        }

        val user = UserUiModel(
            id = userId,
            name = "User $userId",
        )
        onSuccess(user)
    }

    /**
     * CASE 3: Android callback truyền thống với View.OnClickListener.
     *
     * `View.OnClickListener` là callback interface có một method: `onClick(view)`.
     * Android sẽ gọi `onClick` sau khi user click vào View.
     *
     * Đây là callback vì mình không gọi trực tiếp `onClick`.
     * Mình chỉ đăng ký listener, Android framework gọi lại vào đúng thời điểm.
     */
    fun setClickWithCallback(view: View) {
        view.setOnClickListener(
            object : View.OnClickListener {
                override fun onClick(clickedView: View) {
                    clickedView.isSelected = !clickedView.isSelected
                }
            },
        )
    }

    /**
     * CASE 4: Android callback viết bằng lambda.
     *
     * Code này tương đương CASE 3 nhưng ngắn hơn.
     * Kotlin tự convert lambda thành `View.OnClickListener` vì interface đó chỉ có một abstract method.
     *
     * Đây gọi là SAM conversion: Single Abstract Method conversion.
     * Đoàn sẽ gặp nó cực nhiều trong Android: setOnClickListener, doOnTextChanged, setFragmentResultListener...
     */
    fun setClickWithLambda(view: View) {
        view.setOnClickListener { clickedView ->
            clickedView.isSelected = !clickedView.isSelected
        }
    }

    /**
     * CASE 5: Higher-order function.
     *
     * Higher-order function là function nhận function khác làm parameter,
     * hoặc trả về một function.
     *
     * Ở đây `onValidUser` là lambda được truyền vào.
     * Đây là cách viết phổ biến để tách validation khỏi hành động sau validation.
     */
    fun validateUserThenRun(
        user: UserUiModel,
        onValidUser: (UserUiModel) -> Unit,
    ) {
        if (user.id.isNotBlank() && user.name.isNotBlank()) {
            onValidUser(user)
        }
    }

    /**
     * CASE 6: Lambda có return value.
     *
     * `(UserUiModel) -> Boolean` nghĩa là nhận UserUiModel và trả về Boolean.
     * Loại này hay dùng cho filter, validation, permission check, business rule.
     */
    fun filterUsers(
        users: List<UserUiModel>,
        predicate: (UserUiModel) -> Boolean,
    ): List<UserUiModel> {
        return users.filter(predicate)
    }

    /**
     * CASE 7: RecyclerView adapter nhận click callback bằng lambda.
     *
     * Đây là pattern thực tế nên dùng trong Android:
     * - Adapter chỉ biết render item và báo event.
     * - Fragment/Activity/ViewModel owner quyết định click đó làm gì.
     * - Adapter không navigate trực tiếp, không gọi API trực tiếp, không ôm business logic.
     *
     * Với một event đơn giản như click user, lambda đẹp hơn tạo interface riêng.
     */
    class UserListAdapter(
        private val onUserClick: (UserUiModel) -> Unit,
    ) : ListAdapter<UserUiModel, UserListAdapter.UserViewHolder>(UserDiffCallback) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
            val textView = TextView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                val horizontalPadding = 16.dp
                val verticalPadding = 12.dp
                setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)
            }
            return UserViewHolder(textView, onUserClick)
        }

        override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        /**
         * ViewHolder giữ reference tới lambda click.
         *
         * Lưu ý thực tế:
         * - Không truyền Activity vào ViewHolder nếu không cần.
         * - Chỉ truyền callback hành vi như `(UserUiModel) -> Unit`.
         * - Khi bind item mới, click listener gọi callback với đúng item hiện tại.
         */
        class UserViewHolder(
            private val textView: TextView,
            private val onUserClick: (UserUiModel) -> Unit,
        ) : RecyclerView.ViewHolder(textView) {

            fun bind(user: UserUiModel) {
                textView.text = user.name
                textView.setOnClickListener {
                    onUserClick(user)
                }
            }
        }

        /**
         * DiffUtil cũng là một dạng callback object.
         *
         * ListAdapter gọi lại 2 method này để biết:
         * - Hai item có cùng identity không.
         * - Nội dung hai item có thay đổi không.
         *
         * Đây là lý do callback interface vẫn rất hữu ích:
         * contract có tên method rõ, phù hợp khi framework cần nhiều câu trả lời.
         */
        private object UserDiffCallback : DiffUtil.ItemCallback<UserUiModel>() {
            override fun areItemsTheSame(oldItem: UserUiModel, newItem: UserUiModel): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: UserUiModel, newItem: UserUiModel): Boolean {
                return oldItem == newItem
            }
        }
    }

    /**
     * CASE 8: Cách gọi thực tế.
     *
     * Callback interface phù hợp khi caller muốn gom nhiều event vào một object.
     * Lambda phù hợp khi caller chỉ muốn truyền một hành động ngắn.
     */
    fun realWorldUsageExample(view: View, users: List<UserUiModel>) {
        loadUserWithCallback(
            userId = "1",
            callback = object : LoadUserCallback {
                override fun onSuccess(user: UserUiModel) {
                    view.contentDescription = user.name
                }

                override fun onError(error: Throwable) {
                    view.contentDescription = error.message
                }
            },
        )

        loadUserWithLambda(
            userId = "2",
            onSuccess = { user ->
                view.contentDescription = user.name
            },
            onError = { error ->
                view.contentDescription = error.message
            },
        )

        val usersWithName = filterUsers(users) { user ->
            user.name.isNotBlank()
        }

        UserListAdapter { selectedUser ->
            view.contentDescription = selectedUser.name
        }.submitList(usersWithName)
    }
}

private val Int.dp: Int
    get() = (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()
