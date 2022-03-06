(ns aoc.y2020.d14.part-2
  (:require [aoc.y2020.d14.common :refer [parse-command]]))

(defn parse-mask [input]
  (let [ops (->> input
                 reverse
                 (map-indexed (fn [i s] [i s]))
                 (reduce (fn [ops [i s]]
                           (case s
                             \1 (update ops :ones conj (fn [n] (bit-set n i)))
                             \X (update ops :floating conj (fn [n] ((juxt bit-set bit-clear) n i)))
                             ops))
                         {:ones [] :floating []}))]
    (fn [val]
      (let [{:keys [ones floating]} ops
            val (reduce #(%2 %1) val ones)]
        (loop [vals #{val}
               [op & ops] floating]
          (if op
            (recur (reduce (fn [new-vals val] (clojure.set/union new-vals (set (op val))))
                           #{}
                           vals)
                   ops)
            vals))))))

(defmulti run (fn [{cmd :cmd} _ _] cmd))

(defmethod run :mask
  [{:keys [val]} _ mem]
  (let [mask (parse-mask val)]
    [mask mem]))

(defmethod run :mem
  [{:keys [reg val]} mask mem]
  (let [mem (reduce (fn [mem' reg']
                      (assoc mem' reg' val))
                    mem
                    (mask reg))]
    [mask mem]))

(defn process-command [command mask mem]
  (let [command (parse-command command)]
    (run command mask mem)))

(defn process [commands mask mem]
  (if (seq commands)
    (let [[mask' mem'] (process-command (first commands) mask mem)]
      (recur (rest commands) mask' mem'))
    mem))
