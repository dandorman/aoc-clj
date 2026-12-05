(ns aoc.y2026.d04
  (:require
    [clojure.string :as str]))

(defn check-program [program target]
  (reduce (fn [program idx]
            (cond
              ; we've run off the end of the barcode; program's good, we're done
              (<= (count target) idx)
              (reduced program)

              ; the positions are equal (same letter or both ?s)
              (= (nth program idx) (nth target idx))
              program

              ; the target is a ?, so any letter in program is fine
              (= (nth target idx) \?)
              program

              ; there's a hard-coded letter at this position, so the program has to match it
              ; replace the program's ? with the target's letter
              (= (nth program idx) \?)
              (assoc program idx (nth target idx))

              ; mismatch; the program doesn't work. Try again
              :else
              (reduced nil)))
          program
          (range (count program))))

(defn process-barcode [barcode]
  (let [barcodev (vec barcode)]
    (loop [program (subvec barcodev 0 1)
           idx (count program)]
      (if (<= (count barcodev) idx)
        program
        (let [target (subvec barcodev
                             idx
                             (min (+ idx (count program)) (count barcodev)))
              program' (check-program program target)]
          (if program'
            (recur program' (+ idx (count program)))
            (recur (subvec barcodev 0 (inc (count program)))
                   (inc (count program)))))))))

(defn part-1 [input]
  (->> input
       str/split-lines
       (transduce
         (comp
           (map process-barcode)
           (map count))
         +)))


(defn part-2 [input]
  (->> input
       str/split-lines
       (apply str)
       process-barcode
       count))
