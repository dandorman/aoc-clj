(ns aoc.y2023.d11-test
  (:require [aoc.util :as u]
            [aoc.y2023.d11 :refer [distances parse-input part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 11 "example"))

(def input (u/input 2023 11))

(deftest distances-test
  (are [input expansion output] (= output (-> input parse-input (distances expansion)))
                                example-input 2 374
                                example-input 10 1030
                                example-input 100 8410))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 374
                      input 10494813))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      input 840988812853))
