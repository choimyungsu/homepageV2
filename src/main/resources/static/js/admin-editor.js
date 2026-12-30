/* =====================================================================
   Minimal WYSIWYG editor + shared upload helper for admin forms.
   Data attributes:
     .editor-toolbar[data-editor=ID]  -> toolbar buttons for #ID
     [data-upload=TARGET]             -> upload a file and put URL in #TARGET
   ===================================================================== */
(function () {
  'use strict';

  var uploadTarget = null;
  var fileInput = document.getElementById('hiddenFileInput');

  function upload(file) {
    var fd = new FormData();
    fd.append('file', file);
    return fetch('/admin/api/upload', { method: 'POST', body: fd })
      .then(function (r) { return r.json(); })
      .then(function (res) {
        if (!res.ok) { alert(res.message || '업로드에 실패했습니다.'); return null; }
        return res.url;
      })
      .catch(function () { alert('업로드 중 오류가 발생했습니다.'); return null; });
  }

  if (fileInput) {
    fileInput.addEventListener('change', function () {
      var f = fileInput.files && fileInput.files[0];
      if (!f || !uploadTarget) return;
      upload(f).then(function (url) {
        if (!url) return;
        if (uploadTarget.mode === 'editor') {
          var editor = document.getElementById(uploadTarget.id);
          if (editor) {
            editor.focus();
            document.execCommand('insertHTML', false, '<img src="' + url + '" alt="이미지">');
          }
        } else {
          var input = document.getElementById(uploadTarget.id);
          if (input) {
            input.value = url;
            input.dispatchEvent(new Event('input'));
            var preview = document.getElementById('thumbPreview');
            if (preview) preview.innerHTML = '<img src="' + url + '" alt="썸네일">';
          }
        }
      });
      fileInput.value = '';
    });
  }

  document.querySelectorAll('[data-upload]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var id = btn.getAttribute('data-upload');
      uploadTarget = { id: id, mode: id === 'thumbnailInput' ? 'field' : 'editor' };
      fileInput.click();
    });
  });

  /* ---------------------------------------------- toolbars */
  document.querySelectorAll('.editor-toolbar').forEach(function (bar) {
    var editorId = bar.getAttribute('data-editor');
    var editor = document.getElementById(editorId);
    if (!editor) return;

    bar.querySelectorAll('button').forEach(function (b) {
      b.addEventListener('click', function () {
        var cmd = b.getAttribute('data-cmd');
        var val = b.getAttribute('data-val');
        if (!cmd) return;
        editor.focus();
        if (cmd === 'createLink') {
          var url = prompt('링크 주소(URL)를 입력하세요:', 'https://');
          if (url) document.execCommand('createLink', false, url);
        } else if (cmd === 'formatBlock') {
          document.execCommand('formatBlock', false, val);
        } else {
          document.execCommand(cmd, false, null);
        }
      });
    });
  });

  /* ---------------------------------------------- sync editor -> hidden textarea on submit */
  document.querySelectorAll('form').forEach(function (form) {
    form.addEventListener('submit', function () {
      var editor = document.getElementById('contentEditor');
      var input = document.getElementById('contentInput');
      if (editor && input) input.value = editor.innerHTML;
    });
  });
})();
