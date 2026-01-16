#!/usr/bin/env bb

(def tables
  (with-open [reader (io/reader "LGPL-3+.csv")]
    (doall
     (csv/read-csv reader))))

(def owner-agrees (set (map first (with-open [reader (io/reader "permissions.csv")]
                                    (doall
                                     (csv/read-csv reader))))))

(defn extract-copyright-holders
  "Extract a sequence of copyright holders from a string as returned
  by `licensecheck`"
  [copyright-holders]
  (->> (str/split copyright-holders #"/")
       (map str/trim)
       (map #(str/replace % #"^[-,0-9 ]+" ""))))

(defn owner-and-table
  "Return a sequence of vectors of owners and the table that they have
  copyrights on"
  [[table _ copyright-holders]]
  (map #(vector % table) (extract-copyright-holders copyright-holders)))

(reverse
 (sort-by #(second %)
          (map (fn [[k v]]
                 (let [tables (map second v)]
                   [k (count tables) tables]))
               (group-by first
                         (filter (fn [[k v]] (when-not (owner-agrees k) [k v]))
                                 (mapcat owner-and-table tables))))))
