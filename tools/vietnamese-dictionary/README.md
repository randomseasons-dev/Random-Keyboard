`main_vi.combined.gz` is the source of `app/src/main/assets/dicts/main_vi.dict`. The unit test `DictionaryTest.buildVietnameseDictionary` converts it.

To recreate it, put the Leipzig news sentences and the OPUS OpenSubtitles file (`subs.gz`) in this folder, then:

```
python count.py news 0 n0.pkl <sentences.txt>   # and part 1 -> n1.pkl
python count.py subs 0 s0.pkl                   # and parts 1, 2, 3 -> s1.pkl, s2.pkl, s3.pkl
python make_word_list.py
gzip -9 main_vi.combined
```
